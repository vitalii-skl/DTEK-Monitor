package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.User;
import dev.vitalii.dtekmonitor.core.repository.UserRepository;
import dev.vitalii.dtekmonitor.core.exception.DuplicateUserEmailException;
import dev.vitalii.dtekmonitor.core.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Locale;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final Clock clock;


    @Transactional
    public User create(String email, String passwordHash, String name) {
        final String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateUserEmailException(normalizedEmail);
        }

        final User user = new User(normalizedEmail, passwordHash, clock.instant());
        user.setName(normalizeName(name));

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findActiveById(Long id) {
        return getActiveUserOrThrow(id);
    }

    @Transactional
    public User updateName(Long id, String name) {
        final User user = getActiveUserOrThrow(id);

        user.setName(normalizeName(name));

        return user;
    }

    @Transactional
    public void deactivateById(Long id) {
        final User user = getActiveUserOrThrow(id);

        user.setDeactivatedAt(clock.instant());
    }

    private String normalizeName(String name) {
        if (name == null) {
            return null;
        }

        final String trimmed = name.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }

    private User getActiveUserOrThrow(Long userId) {
        return userRepository.findByIdAndDeactivatedAtIsNull(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
