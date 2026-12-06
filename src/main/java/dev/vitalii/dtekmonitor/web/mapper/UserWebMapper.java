package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.entity.User;
import dev.vitalii.dtekmonitor.web.dto.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserWebMapper {

    @Mapping(target = "active", expression = "java(user.getDeactivatedAt() == null)")
    UserResponse toResponse(User user);
}
