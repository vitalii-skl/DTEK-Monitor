package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.core.entity.UserAddress;
import dev.vitalii.dtekscraper.core.exception.DtekAddressHasNotGroupsException;
import dev.vitalii.dtekscraper.core.exception.DtekAddressNotExistException;
import dev.vitalii.dtekscraper.core.exception.DuplicateUserAddressException;
import dev.vitalii.dtekscraper.core.exception.StreetNotFoundException;
import dev.vitalii.dtekscraper.core.repository.StreetRepository;
import dev.vitalii.dtekscraper.core.repository.UserAddressRepository;
import dev.vitalii.dtekscraper.core.repository.UserRepository;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.HomeNumRequest;
import dev.vitalii.dtekscraper.integration.dto.HomeNumResponse;
import dev.vitalii.dtekscraper.integration.exception.DtekException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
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
    private final DtekScraperService dtekScraperService;
    private final TransactionTemplate transactionTemplate;


    public UserAddress create(Long userId, Long streetId, String building) {
        final Street street = streetRepository.findById(streetId)
                .orElseThrow(() -> new StreetNotFoundException(streetId));

        if (isAddressAlreadyAdded(userId, streetId, building)) {
            throw new DuplicateUserAddressException(streetId, building);
        }

        final HomeNumResponse response = dtekScraperService.getHomeNum(HomeNumRequest.forStreet(street.getName()));

        final List<String> groups = extractGroups(response, street, building);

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

    private List<String> extractGroups(HomeNumResponse response, Street street, String building) {
        if (response == null || response.data() == null || response.data().isEmpty()) {
            throw new DtekException(HttpStatus.SERVICE_UNAVAILABLE, "Unexpected error");
        }

        final HomeNumResponse.Datum datum = response.data().get(building);

        if (datum == null) {
            throw new DtekAddressNotExistException("DTEK Address don't exist: '%s, %s'".formatted(street.getName(), building));
        }

        final List<String> groups = datum.subTypeReason();

        if (groups == null || groups.isEmpty()) {
            throw new DtekAddressHasNotGroupsException("DTEK Address don't have groups: '%s, %s'".formatted(street.getName(), building));
        }

        return groups;
    }

    private boolean isAddressAlreadyAdded(Long userId, Long streetId, String building) {
        return userAddressRepository.existsByUserIdAndStreetIdAndBuilding(userId, streetId, building);
    }

    private boolean isMainAddressExists(Long userId) {
        return userAddressRepository.existsByUserIdAndMainTrue(userId);
    }
}
