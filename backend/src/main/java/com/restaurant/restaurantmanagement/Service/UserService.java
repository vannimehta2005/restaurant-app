package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.user.*;
import com.restaurant.restaurantmanagement.Exceptions.BadRequestException;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.ForbiddenException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.User;
import com.restaurant.restaurantmanagement.Repo.IUserRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.Role;
import com.restaurant.restaurantmanagement.Util.TextUtil;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/** Staff management. Only managers reach these methods (see UserController). */
@Service
public class UserService {

    private static final Set<String> ALL_ROLES = Set.of(Role.MANAGER, Role.WAITER, Role.CHEF);

    private final IUserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(IUserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDto createUser(CreateUserDto dto) {
        // The DTO already limits the role to WAITER/CHEF; this is a second safety check.
        if (!Role.WAITER.equals(dto.role) && !Role.CHEF.equals(dto.role)) {
            throw new BadRequestException("role must be WAITER or CHEF");
        }
        checkPasswordLength(dto.password);

        String email = normalizeEmail(dto.email);
        if (userRepo.existsByEmail(email)) {
            throw new ConflictException("A user with email " + email + " already exists");
        }

        User user = new User();
        user.fullName = dto.fullName.trim();
        user.email = email;
        user.passwordHash = passwordEncoder.encode(dto.password);
        user.role = dto.role;
        user.phone = TextUtil.clean(dto.phone);
        user.isActive = true;
        user.createdAt = LocalDateTime.now();
        return DtoMapper.toUserDto(userRepo.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> listUsers(String role, Boolean isActive) {
        if (role != null && !ALL_ROLES.contains(role)) {
            throw new BadRequestException("role must be MANAGER, WAITER or CHEF");
        }
        return userRepo.findAll(Sort.by("fullName")).stream()
                .filter(user -> role == null || role.equals(user.role))
                .filter(user -> isActive == null || isActive.equals(user.isActive))
                .map(DtoMapper::toUserDto)
                .toList();
    }

    /** Active waiters (id + name only). Used by waiters to choose a collaborator for an order. */
    @Transactional(readOnly = true)
    public List<WaiterOptionDto> listActiveWaiters() {
        return userRepo.findByRoleAndIsActive(Role.WAITER, true).stream()
                .sorted(java.util.Comparator.comparing((User user) -> user.fullName))
                .map(user -> new WaiterOptionDto(user.userId, user.fullName))
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUser(Long id) {
        return DtoMapper.toUserDto(findUser(id));
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UpdateUserDto dto) {
        User user = findUser(id);
        requireStaffAccount(user);

        String email = normalizeEmail(dto.email);
        if (userRepo.existsByEmailAndUserIdNot(email, id)) {
            throw new ConflictException("A user with email " + email + " already exists");
        }

        user.fullName = dto.fullName.trim();
        user.email = email;
        user.phone = TextUtil.clean(dto.phone);
        if (dto.newPassword != null && !dto.newPassword.isBlank()) {
            checkPasswordLength(dto.newPassword);
            user.passwordHash = passwordEncoder.encode(dto.newPassword);
        }
        return DtoMapper.toUserDto(userRepo.save(user));
    }

    @Transactional
    public UserResponseDto updateStatus(Long id, UpdateUserStatusDto dto, AuthUser current) {
        User user = findUser(id);
        if (user.userId.equals(current.userId())) {
            throw new BadRequestException("You cannot change the status of your own account");
        }
        requireStaffAccount(user);

        user.isActive = dto.isActive;
        return DtoMapper.toUserDto(userRepo.save(user));
    }

    private User findUser(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new NotFoundException("User not found with id " + id));
    }

    /** Managers manage waiters and chefs; MANAGER accounts are not editable through the API. */
    private void requireStaffAccount(User user) {
        if (Role.MANAGER.equals(user.role)) {
            throw new ForbiddenException("Manager accounts cannot be changed through this API");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    // BCrypt only looks at the first 72 bytes of a password.
    private void checkPasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("password must be at most 72 bytes long");
        }
    }
}
