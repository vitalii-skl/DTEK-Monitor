package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.core.mapper.GroupResponseMapper;
import dev.vitalii.dtekscraper.core.service.GroupService;
import dev.vitalii.dtekscraper.web.dto.response.GroupResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/api/v1/outages/groups")
@RestController
public class GroupController {

    private final GroupService groupService;
    private final GroupResponseMapper groupResponseMapper;


    @GetMapping
    public List<GroupResponse> getActiveGroups() {
        return groupResponseMapper.toResponses(groupService.getActiveGroups());
    }
}
