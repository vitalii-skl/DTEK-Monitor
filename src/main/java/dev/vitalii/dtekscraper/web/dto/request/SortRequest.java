package dev.vitalii.dtekscraper.web.dto.request;

import org.springframework.data.domain.Sort;

public record SortRequest(
        String by,
        Sort.Direction direction
) {
    public static Sort toSort(SortRequest request, String defaultBy) {
        if (request == null) {
            return Sort.by(Sort.Direction.ASC, defaultBy);
        }

        final String property = (request.by() == null || request.by().isBlank())
                ? defaultBy
                : request.by().trim();

        final Sort.Direction direction = (request.direction() == null)
                ? Sort.Direction.ASC
                : request.direction();

        return Sort.by(direction, property);
    }
}
