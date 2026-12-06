package dev.vitalii.dtekmonitor.core.mapper;

import dev.vitalii.dtekmonitor.core.entity.Street;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface StreetMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deactivatedAt", ignore = true)
    @Mapping(target = "name", source = "name")
    Street toEntity(String name);
}
