package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.core.exception.StreetNotFoundException;
import dev.vitalii.dtekscraper.core.repository.StreetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class StreetService {

    private final StreetRepository streetRepository;


    @Transactional(readOnly = true)
    public Page<Street> findActive(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return streetRepository.findAllActive(pageable);
        }
        return streetRepository.findActive(query.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Street findById(Long id) {
        return streetRepository.findByIdAndDeactivatedAtIsNull(id)
                .orElseThrow(() -> new StreetNotFoundException(id));
    }
}
