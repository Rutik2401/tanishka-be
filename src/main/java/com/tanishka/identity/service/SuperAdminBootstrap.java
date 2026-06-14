package com.tanishka.identity.service;

import com.tanishka.identity.config.SuperAdminProperties;
import com.tanishka.identity.domain.Role;
import com.tanishka.identity.domain.User;
import com.tanishka.identity.repo.RoleRepository;
import com.tanishka.identity.repo.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds the break-glass super-admin on first boot (only if the email is unused),
 * using the configured password so it can be BCrypt-hashed. See docs/03 §5.
 */
@Component
public class SuperAdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminBootstrap.class);

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final SuperAdminProperties props;

    public SuperAdminBootstrap(UserRepository users, RoleRepository roles,
                               PasswordEncoder passwordEncoder, SuperAdminProperties props) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.props = props;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String email = props.email() == null ? null : props.email().toLowerCase();
        if (email == null || props.password() == null) {
            log.warn("Super-admin not configured (app.super-admin.*); skipping bootstrap.");
            return;
        }
        if (users.existsByEmail(email)) {
            return;
        }
        Role superAdmin = roles.findByCode("SUPER_ADMIN")
                .orElseThrow(() -> new IllegalStateException("SUPER_ADMIN role missing — check V2 seed"));
        User admin = User.newStaff("Super Admin", email, passwordEncoder.encode(props.password()));
        admin.addRole(superAdmin);
        users.save(admin);
        log.info("Bootstrapped super-admin user: {}", email);
    }
}
