package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.core.service.UserService;
import dev.vitalii.dtekmonitor.web.dto.request.UpdateUserRequest;
import dev.vitalii.dtekmonitor.web.dto.response.UserResponse;
import dev.vitalii.dtekmonitor.web.mapper.UserWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@RestController
public class UserController {

    private final UserService userService;
    private final UserWebMapper userWebMapper;


    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        return userWebMapper.toResponse(userService.findActiveById(id));
    }

    @PatchMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userWebMapper.toResponse(userService.updateName(id, request.name()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        userService.deactivateById(id);

        return ResponseEntity.noContent().build();
    }
}
