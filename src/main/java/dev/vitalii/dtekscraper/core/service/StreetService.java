package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.core.exception.StreetNotFoundException;
import dev.vitalii.dtekscraper.core.repository.StreetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class StreetService {

    private final StreetRepository streetRepository;


    public Page<Street> streets(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return streetRepository.findActiveStreetNames(pageable);
        }
        return streetRepository.findActiveStreetNames(query.trim(), pageable);
    }

    public Street findById(Long id) {
        return streetRepository.findByIdAndDeactivatedAtIsNull(id)
                .orElseThrow(() -> new StreetNotFoundException(id));
    }
}
