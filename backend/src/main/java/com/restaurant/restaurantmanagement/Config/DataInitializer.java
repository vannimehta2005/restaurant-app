package com.restaurant.restaurantmanagement.Config;

import com.restaurant.restaurantmanagement.Model.User;
import com.restaurant.restaurantmanagement.Repo.IUserRepo;
import com.restaurant.restaurantmanagement.Util.AppConstants.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * There is no public registration, so the very first MANAGER has to come from somewhere.
 * On startup, if the database has NO manager yet and BOOTSTRAP_MANAGER_EMAIL / BOOTSTRAP_MANAGER_PASSWORD
 * are set, this creates one. After that the manager creates all other staff through the API.
 * If a manager already exists, this does nothing.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final IUserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final String managerEmail;
    private final String managerPassword;
    private final String managerName;

    public DataInitializer(IUserRepo userRepo,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.bootstrap.manager-email:}") String managerEmail,
                           @Value("${app.bootstrap.manager-password:}") String managerPassword,
                           @Value("${app.bootstrap.manager-name:Restaurant Manager}") String managerName) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.managerEmail = managerEmail;
        this.managerPassword = managerPassword;
        this.managerName = managerName;
    }

    @Override
    public void run(String... args) {
        if (userRepo.existsByRole(Role.MANAGER)) {
            return;
        }
        if (managerEmail.isBlank() || managerPassword.isBlank()) {
            log.warn("No MANAGER exists yet and BOOTSTRAP_MANAGER_EMAIL / BOOTSTRAP_MANAGER_PASSWORD are not set. "
                    + "Nobody will be able to log in until a first manager is created.");
            return;
        }
        if (managerPassword.length() < 8 || managerPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            log.error("BOOTSTRAP_MANAGER_PASSWORD must be between 8 and 72 characters. First manager not created.");
            return;
        }

        User manager = new User();
        manager.fullName = managerName;
        manager.email = managerEmail.trim().toLowerCase();
        manager.passwordHash = passwordEncoder.encode(managerPassword);
        manager.role = Role.MANAGER;
        manager.isActive = true;
        manager.createdAt = LocalDateTime.now();
        userRepo.save(manager);
        log.info("Created the first MANAGER account: {}", manager.email);
    }
}
