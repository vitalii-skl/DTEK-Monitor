package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.web.mapper.GroupWebMapper;
import dev.vitalii.dtekmonitor.core.service.GroupService;
import dev.vitalii.dtekmonitor.web.dto.response.GroupResponse;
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
    private final GroupWebMapper groupWebMapper;


    @GetMapping
    public List<GroupResponse> getActiveGroups() {
        return groupWebMapper.toResponses(groupService.getActiveGroups());
    }
}
