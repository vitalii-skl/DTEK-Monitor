package dev.vitalii.dtekmonitor.config;

import dev.vitalii.dtekmonitor.core.entity.User;
import dev.vitalii.dtekmonitor.core.model.Role;
import dev.vitalii.dtekmonitor.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

@Log4j2
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "dtek.bootstrap.admin",
        name = {"email", "password"}
)
@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Value("${dtek.bootstrap.admin.email}")
    private String email;

    @Value("${dtek.bootstrap.admin.password}")
    private String password;


    @Transactional
    @Override
    public void run(@NonNull ApplicationArguments args) {
        final String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);

        if (normalizedEmail.isBlank() || password.isBlank()) {
            return;
        }

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }

        final Instant now = clock.instant();

        final User admin = new User();

        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);

        userRepository.save(admin);

        log.info("Bootstrapped initial admin user: {}", normalizedEmail);
    }
}
