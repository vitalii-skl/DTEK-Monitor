package dev.vitalii.dtekmonitor.web.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<E>(
        List<E> elements,
        int page,
        int pageSize,
        int numberOfElements,
        long totalElements,
        int totalPages,
        boolean hasNext
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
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
