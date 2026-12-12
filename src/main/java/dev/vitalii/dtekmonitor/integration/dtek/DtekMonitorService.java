package dev.vitalii.dtekmonitor.integration.dtek;

import dev.vitalii.dtekmonitor.integration.dtek.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Log4j2
@RequiredArgsConstructor
@Service
public class DtekMonitorService {

    private final ObjectMapper objectMapper;
    private final PlaywrightRequestExecutor playwrightRequestExecutor;


    public StreetsResponse getStreets() {
        log.info("Executing DTEK getStreets...");

        final String response = playwrightRequestExecutor
                .execute(FormDataProducer.forGetStreets());

        return objectMapper.readValue(response, StreetsResponse.class);
    }

    public HomeNumResponse getHomeNum(HomeNumRequest request) {
        log.info(
                "Executing DTEK getHomeNum: street={}, houseNum={}, updateFact={} ...",
                request.street(),
                request.houseNum(),
                request.updateFact()
        );

        final String response = playwrightRequestExecutor
                .execute(FormDataProducer.forGetHomeNum(request.street(), request.houseNum(), request.updateFact()));

        return objectMapper.readValue(response, HomeNumResponse.class);
    }

    public CheckDisconUpdateResponse checkDisconUpdate(CheckDisconUpdateRequest request) {
        log.info(
                "Executing DTEK checkDisconUpdate: update={} ...",
                request.update()
        );

        final String response = playwrightRequestExecutor
                .execute(FormDataProducer.forCheckDisconUpdate(request.update()));

        return objectMapper.readValue(response, CheckDisconUpdateResponse.class);
    }
}
