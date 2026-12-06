package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.core.entity.UserAddress;
import dev.vitalii.dtekscraper.core.exception.DtekAddressHasNotGroupsException;
import dev.vitalii.dtekscraper.core.exception.DtekAddressNotExistException;
import dev.vitalii.dtekscraper.core.exception.DuplicateUserAddressException;
import dev.vitalii.dtekscraper.core.exception.StreetNotFoundException;
import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.core.repository.StreetRepository;
import dev.vitalii.dtekscraper.core.repository.UserAddressRepository;
import dev.vitalii.dtekscraper.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.util.List;

@RequiredArgsConstructor
@Service
public class UserAddressService {

    private final UserAddressRepository userAddressRepository;
    private final StreetRepository streetRepository;
    private final UserRepository userRepository;
    private final Clock clock;
    private final BuildingService buildingService;
    private final TransactionTemplate transactionTemplate;


    public UserAddress create(Long userId, Long streetId, String building) {
        final Street street = streetRepository.findById(streetId)
                .orElseThrow(() -> new StreetNotFoundException(streetId));

        if (userAddressRepository.existsByUserIdAndStreetIdAndBuilding(userId, streetId, building)) {
            throw new DuplicateUserAddressException(streetId, building);
        }

        final StreetBuildings streetBuildings = buildingService.getStreetBuildings(street);

        final List<String> groups = extractGroups(streetBuildings, building);

        try {
            return transactionTemplate.execute(_ -> userAddressRepository.saveAndFlush(
                    new UserAddress(
                            userRepository.getReferenceById(userId),
                            street,
                            building,
                            groups,
                            !isMainAddressExists(userId),
                            clock.instant()
                    )
            ));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateUserAddressException(streetId, building, e);
        }
    }

    private List<String> extractGroups(StreetBuildings streetBuildings, String building) {
        final StreetBuildings.Building found = streetBuildings.findBuilding(building)
                .orElseThrow(() -> new DtekAddressNotExistException("DTEK Address don't exist: '%s, %s'".formatted(streetBuildings.streetName(), building)));

        final List<String> groups = found.groups();

        if (groups == null || groups.isEmpty()) {
            throw new DtekAddressHasNotGroupsException("DTEK Address don't have groups: '%s, %s'".formatted(streetBuildings.streetName(), building));
        }

        return groups;
    }

    private boolean isMainAddressExists(Long userId) {
        return userAddressRepository.existsByUserIdAndMainTrue(userId);
    }
}
