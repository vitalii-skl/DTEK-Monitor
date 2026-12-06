package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.entity.Street;
import dev.vitalii.dtekmonitor.web.dto.response.PageResponse;
import dev.vitalii.dtekmonitor.web.dto.response.StreetResponse;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

@Mapper
public interface StreetWebMapper {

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
