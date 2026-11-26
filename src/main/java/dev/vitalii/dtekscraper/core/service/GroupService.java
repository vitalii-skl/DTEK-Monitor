package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.GroupCache;
import dev.vitalii.dtekscraper.web.dto.response.GroupResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class GroupService {

    private final GroupCache groupCache;


    public List<GroupResponse> groups() {
        return groupCache.get();
    }
}
