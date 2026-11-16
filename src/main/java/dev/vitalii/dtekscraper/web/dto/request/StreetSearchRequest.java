package dev.vitalii.dtekscraper.web.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public record StreetSearchRequest(
        @Size(max = 100)
        String query,

        @Min(0)
        Integer page,

        @Min(1)
        @Max(100)
        Integer size
) {
    public Pageable toPageable() {
        return PageRequest
                .of(
                        page == null ? 0 : page,
                        size == null ? 20 : size,
                        Sort.by("name").ascending()
                );
    }
}
