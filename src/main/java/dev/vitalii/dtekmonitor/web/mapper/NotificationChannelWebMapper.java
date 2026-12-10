package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannel;
import dev.vitalii.dtekmonitor.web.dto.response.NotificationChannelResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface NotificationChannelWebMapper {

    NotificationChannelResponse toResponse(NotificationChannel channel);

    List<NotificationChannelResponse> toResponses(List<NotificationChannel> channels);
}
