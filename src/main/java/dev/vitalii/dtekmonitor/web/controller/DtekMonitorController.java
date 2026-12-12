package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.integration.dtek.DtekMonitorService;
import dev.vitalii.dtekmonitor.integration.dtek.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/dtek-integration/v1")
@RestController
public class DtekMonitorController {

    private final DtekMonitorService service;


    @GetMapping("/getStreets")
    public StreetsResponse getStreets() {
        return service.getStreets();
    }

    @GetMapping("/getHomeNum")
    public HomeNumResponse homeNum(@Valid HomeNumRequest request) {
        return service.getHomeNum(request);
    }

    @GetMapping("/checkDisconUpdate")
    public CheckDisconUpdateResponse checkDisconUpdate(@Valid CheckDisconUpdateRequest request) {
        return service.checkDisconUpdate(request);
    }
}
