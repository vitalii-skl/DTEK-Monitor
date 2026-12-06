package dev.vitalii.dtekmonitor.core.exception;

public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException(Long id) {
        super("User", "ID", id);
    }
}
