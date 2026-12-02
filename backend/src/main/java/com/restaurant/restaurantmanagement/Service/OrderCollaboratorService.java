package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.order.AddCollaboratorDto;
import com.restaurant.restaurantmanagement.DTO.order.CollaboratorResponseDto;
import com.restaurant.restaurantmanagement.Exceptions.BadRequestException;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.Order;
import com.restaurant.restaurantmanagement.Model.OrderCollaborator;
import com.restaurant.restaurantmanagement.Model.User;
import com.restaurant.restaurantmanagement.Repo.IOrderCollaboratorRepo;
import com.restaurant.restaurantmanagement.Repo.IUserRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.EventType;
import com.restaurant.restaurantmanagement.Util.AppConstants.OrderStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lets several waiters work on the same order.
 * Managers and waiters with access to the order can add/remove collaborators.
 * Only active waiters can be added.
 */
@Service
public class OrderCollaboratorService {

    private final IOrderCollaboratorRepo collaboratorRepo;
    private final IUserRepo userRepo;
    private final OrderAccessService accessService;
    private final OrderEventService eventService;

    public OrderCollaboratorService(IOrderCollaboratorRepo collaboratorRepo, IUserRepo userRepo,
                                    OrderAccessService accessService, OrderEventService eventService) {
        this.collaboratorRepo = collaboratorRepo;
        this.userRepo = userRepo;
        this.accessService = accessService;
        this.eventService = eventService;
    }

    @Transactional
    public CollaboratorResponseDto addCollaborator(Long orderId, AddCollaboratorDto dto, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireManagerOrWaiterWithAccess(order, user);
        if (OrderStatus.CANCELLED.equals(order.orderStatus)) {
            throw new ConflictException("Cannot add collaborators to a cancelled order");
        }

        User target = userRepo.findById(dto.userId)
                .orElseThrow(() -> new NotFoundException("User not found with id " + dto.userId));
        if (!Role.WAITER.equals(target.role) || !Boolean.TRUE.equals(target.isActive)) {
            throw new BadRequestException("Only active waiters can be added as collaborators");
        }
        if (order.createdBy.userId.equals(target.userId)) {
            throw new ConflictException(target.fullName + " created this order and already has full access");
        }
        if (collaboratorRepo.existsByOrder_OrderIdAndUser_UserId(orderId, target.userId)) {
            throw new ConflictException(target.fullName + " is already a collaborator on this order");
        }

        User addedBy = userRepo.findById(user.userId()).orElseThrow(() -> new NotFoundException("User not found"));

        OrderCollaborator collaborator = new OrderCollaborator();
        collaborator.order = order;
        collaborator.user = target;
        collaborator.addedBy = addedBy;
        collaborator.addedAt = LocalDateTime.now();
        collaborator = collaboratorRepo.save(collaborator);

        eventService.record(order, user.userId(), EventType.COLLABORATOR_ADDED, null, target.fullName,
                target.fullName + " was added as a collaborator");
        return DtoMapper.toCollaboratorDto(collaborator);
    }

    @Transactional(readOnly = true)
    public List<CollaboratorResponseDto> listCollaborators(Long orderId, AuthUser user) {
        Order order = accessService.getOrder(orderId);
        accessService.requireManagerOrWaiterWithAccess(order, user);
        return collaboratorRepo.findByOrder_OrderIdOrderByAddedAtAsc(orderId).stream()
                .map(DtoMapper::toCollaboratorDto)
                .toList();
    }

    @Transactional
    public void removeCollaborator(Long orderId, Long userId, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireManagerOrWaiterWithAccess(order, user);

        OrderCollaborator collaborator = collaboratorRepo.findByOrder_OrderIdAndUser_UserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " is not a collaborator on this order"));
        String name = collaborator.user.fullName;
        collaboratorRepo.delete(collaborator);

        eventService.record(order, user.userId(), EventType.COLLABORATOR_REMOVED, name, null,
                name + " was removed as a collaborator");
    }
}
