package dev.vitalii.dtekmonitor.web.dto.request;

import org.springframework.data.domain.Sort;

public enum SortDirection {

    ASC(Sort.Direction.ASC),
    DESC(Sort.Direction.DESC),
    ;

    private final Sort.Direction direction;


    SortDirection(Sort.Direction direction) {
        this.direction = direction;
    }

    public Sort.Direction direction() {
        return direction;
    }
}
