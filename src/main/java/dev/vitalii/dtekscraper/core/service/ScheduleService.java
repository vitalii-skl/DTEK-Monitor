package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.mapper.ScheduleMapper;
import dev.vitalii.dtekscraper.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateRequest;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@RequiredArgsConstructor
@Service
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;
    private final DtekScraperService dtekScraperService;


    public OutageScheduleResponse schedules(Instant since) {
        final CheckDisconUpdateResponse response = dtekScraperService.checkDisconUpdate(
                new CheckDisconUpdateRequest(
                        DtekDateTimeConverter.toDtekString(since))
        );

        return scheduleMapper.toWebDto(response);
    }
}
