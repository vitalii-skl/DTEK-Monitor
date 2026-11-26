package dev.vitalii.dtekscraper.core.cache;

import dev.vitalii.dtekscraper.web.dto.response.GroupResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class GroupCache {

    private final AtomicReference<List<GroupResponse>> groups = new AtomicReference<>(List.of());


    public void set(List<GroupResponse> groups) {
        this.groups.set(List.copyOf(groups));
    }

    public List<GroupResponse> get() {
        return groups.get();
    }
}
