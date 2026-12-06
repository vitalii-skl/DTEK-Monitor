package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.model.OutageGroup;
import dev.vitalii.dtekmonitor.web.dto.response.GroupResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface GroupWebMapper {

    List<GroupResponse> toResponses(List<OutageGroup> groups);
}
