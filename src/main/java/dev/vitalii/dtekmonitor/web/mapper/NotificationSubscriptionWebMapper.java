package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import dev.vitalii.dtekmonitor.web.dto.response.NotificationSubscriptionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface NotificationSubscriptionWebMapper {

    @Mapping(target = "userNotificationChannelId", source = "userNotificationChannel.id")
    @Mapping(target = "userAddressId", source = "userAddress.id")
    NotificationSubscriptionResponse toResponse(NotificationSubscription entity);

    List<NotificationSubscriptionResponse> toResponses(List<NotificationSubscription> entities);
}
