package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.core.service.UserAddressService;
import dev.vitalii.dtekmonitor.security.Actor;
import dev.vitalii.dtekmonitor.web.dto.request.CreateUserAddressRequest;
import dev.vitalii.dtekmonitor.web.dto.response.UserAddressResponse;
import dev.vitalii.dtekmonitor.web.mapper.UserAddressMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/api/v1/addresses")
@RestController
public class UserAddressController {

    private final UserAddressService userAddressService;
    private final UserAddressMapper userAddressMapper;


    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public UserAddressResponse create(
            @AuthenticationPrincipal Actor actor,
            @Valid @RequestBody CreateUserAddressRequest request) {
        return userAddressMapper.toResponse(
                userAddressService.create(actor.id(), request.streetId(), request.building().strip())
        );
    }
}
