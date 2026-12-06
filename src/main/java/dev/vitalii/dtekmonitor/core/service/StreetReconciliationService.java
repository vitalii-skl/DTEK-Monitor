package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.Street;
import dev.vitalii.dtekmonitor.core.mapper.StreetMapper;
import dev.vitalii.dtekmonitor.core.repository.StreetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Service
public class StreetReconciliationService {

    private final StreetRepository streetRepository;
    private final StreetMapper streetMapper;
    private final Clock clock;


    @Transactional
    public void reconcile(Set<String> fetchedNames) {
        final Instant now = clock.instant();

        final List<Street> streets = streetRepository.findAll();

        for (Street street : streets) {
            final boolean existsInExternalApi = fetchedNames.contains(street.getName());

            if (existsInExternalApi && !street.isActive()) {
                street.setDeactivatedAt(null);
                log.info("Reactivated street: {}", street.getName());
            }

            if (!existsInExternalApi && street.isActive()) {
                street.setDeactivatedAt(now);
                log.info("Deactivated street: {}", street.getName());
            }
        }

        final Map<String, Street> streetsByName = streets.stream()
                .collect(Collectors.toMap(Street::getName, Function.identity()));

        final List<Street> newStreets = fetchedNames.stream()
                .filter(name -> !streetsByName.containsKey(name))
                .map(streetMapper::toEntity)
                .toList();

        if (!newStreets.isEmpty()) {
            streetRepository.saveAll(newStreets);
            log.info("Created {} new streets", newStreets.size());
        }
    }
}
