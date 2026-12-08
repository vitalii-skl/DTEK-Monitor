package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.Street;
import dev.vitalii.dtekmonitor.core.entity.User;
import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import dev.vitalii.dtekmonitor.core.exception.*;
import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import dev.vitalii.dtekmonitor.core.repository.StreetRepository;
import dev.vitalii.dtekmonitor.core.repository.UserAddressRepository;
import dev.vitalii.dtekmonitor.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.SQLException;
import java.time.Clock;
import java.util.List;

@RequiredArgsConstructor
@Service
public class UserAddressService {

    private static final String SQL_STATE_UNIQUE_VIOLATION = "23505";

    private final UserAddressRepository userAddressRepository;
    private final StreetRepository streetRepository;
    private final UserRepository userRepository;
    private final Clock clock;
    private final BuildingService buildingService;
    private final TransactionTemplate transactionTemplate;


    public UserAddress create(Long userId, Long streetId, String building) {
        final Street street = streetRepository.findById(streetId)
                .orElseThrow(() -> new StreetNotFoundException(streetId));
        final User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (userAddressRepository.existsByUserIdAndStreetIdAndBuilding(userId, streetId, building)) {
            throw new DuplicateUserAddressException(streetId, building);
        }

        final StreetBuildings streetBuildings = buildingService.getStreetBuildings(street);

        final List<String> groups = extractGroups(streetBuildings, building);

        try {
            return transactionTemplate.execute(_ -> userAddressRepository.saveAndFlush(
                    new UserAddress(
                            user,
                            street,
                            building,
                            groups,
                            !isMainAddressExists(userId),
                            clock.instant()
                    )
            ));
        } catch (DataIntegrityViolationException e) {
            if (isUniqueConstraintViolation(e)) {
                throw new DuplicateUserAddressException(streetId, building, e);
            }
            throw e;
        }
    }

    private boolean isUniqueConstraintViolation(DataIntegrityViolationException e) {
        return e.getMostSpecificCause() instanceof SQLException sqlException
                && SQL_STATE_UNIQUE_VIOLATION.equals(sqlException.getSQLState());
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
