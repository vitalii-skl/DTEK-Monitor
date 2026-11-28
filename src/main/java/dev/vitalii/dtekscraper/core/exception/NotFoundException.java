package dev.vitalii.dtekscraper.core.exception;

import lombok.Getter;

import java.io.Serializable;

@Getter
public abstract class NotFoundException extends RuntimeException {

    private final String resourceName;
    private final String resourceIdKey;
    private final Serializable resourceIdValue;


    protected NotFoundException(String resourceName, String resourceIdKey, Serializable resourceIdValue) {
        super(
                String.format("%s with %s '%s' not found.", resourceName, resourceIdKey, resourceIdValue)
        );
        this.resourceName = resourceName;
        this.resourceIdKey = resourceIdKey;
        this.resourceIdValue = resourceIdValue;
    }
}
