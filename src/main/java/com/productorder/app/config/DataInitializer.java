package com.productorder.app.config;

import com.productorder.app.entity.Cart;
import com.productorder.app.entity.Role;
import com.productorder.app.entity.User;
import com.productorder.app.repository.CartRepository;
import com.productorder.app.repository.RoleRepository;
import com.productorder.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Runs once at application startup.
 *
 * Creates the three roles (ROLE_USER, ROLE_ADMIN, ROLE_SUPER_ADMIN) if they
 * do not already exist, then seeds a default SUPER_ADMIN account if none is
 * present.
 *
 * IMPORTANT: Change the default super-admin password immediately after the
 * first login, or supply it via an environment variable before going live.
 *
 * Default credentials (dev only):
 *   Email    : superadmin@productorder.com
 *   Password : SuperAdmin@123
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        createRoleIfAbsent(Role.RoleName.ROLE_USER);
        createRoleIfAbsent(Role.RoleName.ROLE_ADMIN);
        createRoleIfAbsent(Role.RoleName.ROLE_SUPER_ADMIN);

        createSuperAdminIfAbsent();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void createRoleIfAbsent(Role.RoleName name) {
        if (roleRepository.findByName(name).isEmpty()) {
            roleRepository.save(new Role(null, name));
            log.info("Created role: {}", name);
        }
    }

    private void createSuperAdminIfAbsent() {
        String email = "superadmin@productorder.com";

        if (userRepository.existsByEmail(email)) {
            log.info("Super-admin account already exists — skipping seed.");
            return;
        }

        Role superAdminRole = roleRepository.findByName(Role.RoleName.ROLE_SUPER_ADMIN)
                .orElseThrow(() -> new IllegalStateException(
                        "ROLE_SUPER_ADMIN not found after creation step — this should never happen."));

        // Password is BCrypt-encoded at startup; plain text never stored
        User superAdmin = User.builder()
                .fullName("Super Admin")
                .email(email)
                .password(passwordEncoder.encode("SuperAdmin@123"))
                .phone("0000000000")
                .enabled(true)
                .roles(Set.of(superAdminRole))
                .build();

        superAdmin = userRepository.save(superAdmin);

        // Every user gets a cart — super admin is no exception
        cartRepository.save(Cart.builder().user(superAdmin).build());

        log.info("================================================================");
        log.info("  Default SUPER_ADMIN account created.");
        log.info("  Email    : {}", email);
        log.info("  Password : SuperAdmin@123");
        log.info("  >>> Change this password before deploying to production! <<<");
        log.info("================================================================");
    }
}
