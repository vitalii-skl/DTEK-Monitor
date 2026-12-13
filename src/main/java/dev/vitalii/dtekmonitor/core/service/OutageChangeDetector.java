package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.model.OutageBuilding;
import dev.vitalii.dtekmonitor.core.model.OutageDetail;
import dev.vitalii.dtekmonitor.core.model.StreetActiveOutages;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class OutageChangeDetector {

    public Map<String, OutageChange> detectChanges(
            StreetActiveOutages previous,
            StreetActiveOutages incoming) {
        final Map<String, OutageDetail> previousByBuilding = indexByBuilding(previous);
        final Map<String, OutageDetail> incomingByBuilding = indexByBuilding(incoming);

        final Map<String, OutageChange> changes = new LinkedHashMap<>();

        for (Map.Entry<String, OutageDetail> entry : incomingByBuilding.entrySet()) {
            final String buildingNumber = entry.getKey();
            final OutageDetail incomingDetail = entry.getValue();
            final OutageDetail previousDetail = previousByBuilding.get(buildingNumber);

            if (previousDetail == null) {
                changes.put(buildingNumber, OutageChange.detected(buildingNumber, incomingDetail));
            } else if (!Objects.equals(previousDetail, incomingDetail)) {
                changes.put(buildingNumber, OutageChange.updated(buildingNumber, previousDetail, incomingDetail));
            }
        }

        for (Map.Entry<String, OutageDetail> entry : previousByBuilding.entrySet()) {
            final String buildingNumber = entry.getKey();

            if (!incomingByBuilding.containsKey(buildingNumber)) {
                changes.put(buildingNumber, OutageChange.cleared(buildingNumber, entry.getValue()));
            }
        }

        return changes;
    }

    private static Map<String, OutageDetail> indexByBuilding(@Nullable StreetActiveOutages snapshot) {
        final Map<String, OutageDetail> result = new LinkedHashMap<>();

        if (snapshot == null || snapshot.buildings() == null) {
            return result;
        }

        for (OutageBuilding building : snapshot.buildings()) {
            if (building == null || building.number() == null || building.detail() == null) {
                continue;
            }

            result.put(building.number(), building.detail());
        }

        return result;
    }


    public record OutageChange(
            Kind kind,
            String buildingNumber,
            @Nullable OutageDetail previous,
            @Nullable OutageDetail current
    ) {
        public static OutageChange detected(String buildingNumber, OutageDetail current) {
            return new OutageChange(Kind.DETECTED, buildingNumber, null, current);
        }

        public static OutageChange updated(String buildingNumber, OutageDetail previous, OutageDetail current) {
            return new OutageChange(Kind.UPDATED, buildingNumber, previous, current);
        }

        public static OutageChange cleared(String buildingNumber, OutageDetail previous) {
            return new OutageChange(Kind.CLEARED, buildingNumber, previous, null);
        }

        public enum Kind {
            DETECTED,
            UPDATED,
            CLEARED,
        }
    }
}
