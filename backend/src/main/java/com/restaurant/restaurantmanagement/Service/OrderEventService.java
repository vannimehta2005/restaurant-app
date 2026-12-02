package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.order.OrderEventResponseDto;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.Order;
import com.restaurant.restaurantmanagement.Model.OrderEvent;
import com.restaurant.restaurantmanagement.Model.User;
import com.restaurant.restaurantmanagement.Repo.IOrderEventRepo;
import com.restaurant.restaurantmanagement.Repo.IUserRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Writes and reads the order history (the OrderEvent table). */
@Service
public class OrderEventService {

    private final IOrderEventRepo eventRepo;
    private final IUserRepo userRepo;
    private final OrderAccessService accessService;

    public OrderEventService(IOrderEventRepo eventRepo, IUserRepo userRepo, OrderAccessService accessService) {
        this.eventRepo = eventRepo;
        this.userRepo = userRepo;
        this.accessService = accessService;
    }

    /**
     * Adds one history line. Call it inside the same transaction as the change it describes,
     * so the change and its history line are saved together or not at all.
     */
    @Transactional
    public void record(Order order, Long performedByUserId, String eventType,
                       String oldValue, String newValue, String description) {
        User performedBy = userRepo.findById(performedByUserId)
                .orElseThrow(() -> new NotFoundException("User not found with id " + performedByUserId));

        OrderEvent event = new OrderEvent();
        event.order = order;
        event.performedBy = performedBy;
        event.eventType = eventType;
        event.oldValue = TextUtil.truncate(oldValue, 255);
        event.newValue = TextUtil.truncate(newValue, 255);
        event.eventDescription = TextUtil.truncate(description, 255);
        event.eventTime = LocalDateTime.now();
        eventRepo.save(event);
    }

    /** History of one order, oldest first. Managers, and waiters with access to the order. */
    @Transactional(readOnly = true)
    public List<OrderEventResponseDto> getHistory(Long orderId, AuthUser user) {
        Order order = accessService.getOrder(orderId);
        accessService.requireManagerOrWaiterWithAccess(order, user);
        return eventRepo.findByOrder_OrderIdOrderByEventTimeAsc(orderId).stream()
                .map(DtoMapper::toEventDto)
                .toList();
    }
}
