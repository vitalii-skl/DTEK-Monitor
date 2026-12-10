package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.UserNotificationChannel;
import dev.vitalii.dtekmonitor.web.dto.response.UserNotificationChannelResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper
public interface UserNotificationChannelWebMapper {

    @Mapping(target = "channelCode", source = "channel.code")
    @Mapping(target = "channelName", source = "channel.name")
    @Mapping(target = "config", source = "config", qualifiedByName = "toConfigView")
    UserNotificationChannelResponse toResponse(UserNotificationChannel entity);

    List<UserNotificationChannelResponse> toResponses(List<UserNotificationChannel> channels);

    @Named("toConfigView")
    default UserNotificationChannelResponse.ConfigView toConfigView(NotificationChannelConfig config) {
        return switch (config) {
            case NotificationChannelConfig.Ntfy(String topicUrl, String token) -> toNtfy(topicUrl, token);
            case NotificationChannelConfig.Telegram(String chatId) -> toTelegram(chatId);
        };
    }

    private static UserNotificationChannelResponse.ConfigView.Ntfy toNtfy(String topicUrl, String token) {
        return new UserNotificationChannelResponse.ConfigView.Ntfy(topicUrl, hasToken(token));
    }

    private static UserNotificationChannelResponse.ConfigView.Telegram toTelegram(String chatId) {
        return new UserNotificationChannelResponse.ConfigView.Telegram(chatId);
    }

    private static boolean hasToken(String token) {
        return token != null
                && !token.isBlank();
    }
}
