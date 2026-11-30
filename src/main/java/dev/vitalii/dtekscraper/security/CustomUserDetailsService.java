package dev.vitalii.dtekscraper.security;

import dev.vitalii.dtekscraper.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@RequiredArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;


    @NonNull
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        final String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        return userRepository.findByEmailIgnoreCase(normalizedEmail)
                .map(SecurityUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalizedEmail));
    }
}
