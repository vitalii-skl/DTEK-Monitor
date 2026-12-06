package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.model.OutageGroup;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class GroupCache {

    private final AtomicReference<List<OutageGroup>> groups = new AtomicReference<>(List.of());


    public void set(List<OutageGroup> groups) {
        this.groups.set(List.copyOf(groups));
    }

    public List<OutageGroup> get() {
        return groups.get();
    }
}
