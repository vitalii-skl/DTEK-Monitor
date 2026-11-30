package dev.vitalii.dtekscraper.web.exception;

import dev.vitalii.dtekscraper.core.exception.NotFoundException;

public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException(Long id) {
        super("User", "ID", id);
    }
}
