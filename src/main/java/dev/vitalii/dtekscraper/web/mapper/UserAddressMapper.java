package dev.vitalii.dtekscraper.web.mapper;

import dev.vitalii.dtekscraper.core.entity.UserAddress;
import dev.vitalii.dtekscraper.web.dto.response.UserAddressResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserAddressMapper {

    @Mapping(target = "streetName", source = "street.name")
    @Mapping(target = "streetId", source = "street.id")
    UserAddressResponse toResponse(UserAddress address);
}
