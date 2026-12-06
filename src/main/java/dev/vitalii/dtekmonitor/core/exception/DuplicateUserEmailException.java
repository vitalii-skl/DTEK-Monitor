package dev.vitalii.dtekmonitor.core.exception;

import lombok.Getter;

@Getter
public class DuplicateUserEmailException extends RuntimeException {

    private final String email;


    public DuplicateUserEmailException(String email) {
        super("Email " + email + " already exists");
        this.email = email;
    }
}
