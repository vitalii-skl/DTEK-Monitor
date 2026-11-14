package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.entity.Street;
import org.springframework.stereotype.Component;

@Component
public class StreetMapper {

    public Street toEntity(String name) {
        final Street street = new Street();

        street.setName(name);

        return street;
    }
}
