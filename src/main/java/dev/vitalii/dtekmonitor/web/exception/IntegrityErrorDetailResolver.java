package dev.vitalii.dtekmonitor.web.exception;

import lombok.experimental.UtilityClass;
import org.hibernate.exception.ConstraintViolationException;

@UtilityClass
public class IntegrityErrorDetailResolver {

    ConstraintViolationException findConstraintViolation(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof ConstraintViolationException cve) {
                return cve;
            }
            current = current.getCause();
        }

        return null;
    }
}
