package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.mapper.ScheduleMapper;
import dev.vitalii.dtekscraper.core.repository.StreetRepository;
import dev.vitalii.dtekscraper.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateRequest;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;

@RequiredArgsConstructor
@Service
public class OutageService {

    private final StreetRepository streetRepository;
    private final DtekScraperService dtekScraperService;
    private final ScheduleMapper scheduleMapper;


    public Page<String> streets(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return streetRepository.findActiveStreetNames(pageable);
        }
        return streetRepository.findActiveStreetNames(query.trim(), pageable);
    }

    public OutageScheduleResponse schedules(Instant since) {
        final CheckDisconUpdateResponse response = dtekScraperService.checkDisconUpdate(
                new CheckDisconUpdateRequest(
                        DtekDateTimeConverter.toDtekString(since))
        );

        return scheduleMapper.toWebDto(response);
    }
}
