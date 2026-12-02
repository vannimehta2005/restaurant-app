package com.restaurant.restaurantmanagement.Security;

import com.restaurant.restaurantmanagement.Model.User;
import com.restaurant.restaurantmanagement.Repo.IUserRepo;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Runs once per request. If the request has "Authorization: Bearer <token>" and the token is valid,
 * it loads the user from the database and marks the request as authenticated.
 *
 * The role and active flag come from the DATABASE, not the token, so deactivating a user
 * or changing a role takes effect immediately.
 *
 * Note: this class is intentionally NOT a @Component. SecurityConfig creates it, so Spring Boot
 * does not register it a second time as a plain servlet filter.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final IUserRepo userRepo;

    public JwtAuthenticationFilter(JwtService jwtService, IUserRepo userRepo) {
        this.jwtService = jwtService;
        this.userRepo = userRepo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            try {
                Jwt jwt = jwtService.decode(token);
                Long userId = Long.valueOf(jwt.getSubject());
                User user = userRepo.findById(userId).orElse(null);

                if (user != null && Boolean.TRUE.equals(user.isActive)) {
                    AuthUser principal = new AuthUser(user.userId, user.email, user.fullName, user.role);
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.role)));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (JwtException | NumberFormatException ex) {
                // Bad or expired token: leave the request unauthenticated.
                // Spring Security will answer 401 for protected endpoints.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
