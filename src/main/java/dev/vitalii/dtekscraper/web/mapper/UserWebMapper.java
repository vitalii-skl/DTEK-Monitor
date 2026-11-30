package dev.vitalii.dtekscraper.web.mapper;

import dev.vitalii.dtekscraper.core.entity.User;
import dev.vitalii.dtekscraper.web.dto.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserWebMapper {

    @Mapping(target = "active", expression = "java(user.getDeactivatedAt() == null)")
    UserResponse toResponse(User user);
}
