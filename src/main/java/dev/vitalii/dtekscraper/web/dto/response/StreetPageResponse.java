package dev.vitalii.dtekscraper.web.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record StreetPageResponse(
        List<String> streets,
        int page,
        int pageSize,
        int numberOfElements,
        long totalElements,
        int totalPages,
        boolean hasNext
) {
    public static StreetPageResponse from(Page<String> page) {
        return new StreetPageResponse(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext()
        );
    }
}
