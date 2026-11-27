package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.model.OutageGroup;
import dev.vitalii.dtekscraper.web.dto.response.GroupResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface GroupResponseMapper {

    List<GroupResponse> toResponses(List<OutageGroup> groups);
}
