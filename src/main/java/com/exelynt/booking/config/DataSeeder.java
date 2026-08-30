package com.exelynt.booking.config;

import com.exelynt.booking.entity.Role;
import com.exelynt.booking.entity.User;
import com.exelynt.booking.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds ADMIN and USER test accounts on first run only (skipped if a user
 * with that username already exists).
 * <p>
 * Seed PASSWORDS have no default value anywhere in the app: they must be
 * supplied via SEED_ADMIN_PASSWORD / SEED_USER_PASSWORD. This class fails
 * fast at startup if either is missing or blank, so the application can
 * never come up with a well-known default credential silently active.
 * Usernames may default since they are not secrets.
 */
@Component
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final String seedAdminUsername;
    private final String seedAdminPassword;
    private final String seedUserUsername;
    private final String seedUserPassword;

    public DataSeeder(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       Environment env) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedAdminUsername = env.getProperty("seed.admin.username", "admin");
        this.seedAdminPassword = requireNonBlank(
                env.getProperty("seed.admin.password"), "SEED_ADMIN_PASSWORD");
        this.seedUserUsername = env.getProperty("seed.user.username", "user");
        this.seedUserPassword = requireNonBlank(
                env.getProperty("seed.user.password"), "SEED_USER_PASSWORD");
    }

    @Override
    public void run(String... args) {
        seedIfMissing(seedAdminUsername, seedAdminPassword, Role.ADMIN);
        seedIfMissing(seedUserUsername, seedUserPassword, Role.USER);
    }

    private void seedIfMissing(String username, String rawPassword, Role role) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .build();
        userRepository.save(user);
        log.info("Seeded {} user '{}'", role, username);
    }

    private static String requireNonBlank(String value, String envVarName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    envVarName + " must be set (no default is provided for seed passwords). "
                            + "See README.md / .env.example.");
        }
        return value;
    }
}
