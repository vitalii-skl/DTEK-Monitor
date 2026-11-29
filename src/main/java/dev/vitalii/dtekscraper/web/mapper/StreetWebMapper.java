package dev.vitalii.dtekscraper.web.mapper;

import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.web.dto.response.PageResponse;
import dev.vitalii.dtekscraper.web.dto.response.StreetResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

@Mapper
public interface StreetWebMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    StreetResponse toResponse(Street street);

    default Page<StreetResponse> toResponses(Page<Street> streets) {
        if (streets == null) {
            return null;
        }
        return streets.map(this::toResponse);
    }

    default PageResponse<StreetResponse> toPageResponse(Page<Street> streets) {
        if (streets == null) {
            return null;
        }
        return PageResponse.from(
                this.toResponses(streets)
        );
    }
}
