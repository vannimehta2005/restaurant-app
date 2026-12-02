package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.auth.LoginRequestDto;
import com.restaurant.restaurantmanagement.DTO.auth.LoginResponseDto;
import com.restaurant.restaurantmanagement.DTO.user.UserResponseDto;
import com.restaurant.restaurantmanagement.Exceptions.ApiException;
import com.restaurant.restaurantmanagement.Exceptions.ForbiddenException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.User;
import com.restaurant.restaurantmanagement.Repo.IUserRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final IUserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Used when the email does not exist, so a wrong email and a wrong password
    // take about the same time to answer (makes guessing which emails exist harder).
    private final String dummyHash;

    public AuthService(IUserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    @Transactional(readOnly = true)
    public LoginResponseDto login(LoginRequestDto dto) {
        String email = dto.email.trim().toLowerCase();
        User user = userRepo.findByEmail(email).orElse(null);

        // BCrypt only uses the first 72 bytes, so longer passwords are rejected outright.
        boolean tooLong = dto.password.getBytes(StandardCharsets.UTF_8).length > 72;
        String hashToCheck = user != null ? user.passwordHash : dummyHash;
        boolean passwordOk = !tooLong && passwordEncoder.matches(dto.password, hashToCheck);

        if (user == null || !passwordOk) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!Boolean.TRUE.equals(user.isActive)) {
            throw new ForbiddenException("This account has been deactivated. Please contact your manager.");
        }

        LoginResponseDto response = new LoginResponseDto();
        response.token = jwtService.generateToken(user);
        response.tokenType = "Bearer";
        response.expiresInMinutes = jwtService.getExpirationMinutes();
        response.user = DtoMapper.toUserDto(user);
        return response;
    }

    @Transactional(readOnly = true)
    public UserResponseDto getCurrentUser(AuthUser current) {
        User user = userRepo.findById(current.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));
        return DtoMapper.toUserDto(user);
    }
}
