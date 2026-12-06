package dev.vitalii.dtekmonitor.web.exception;

import lombok.experimental.UtilityClass;
import org.springframework.beans.TypeMismatchException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.*;
import java.util.stream.Collectors;

@UtilityClass
class RequestErrorDetailResolver {

    private static final String DEFAULT_MALFORMED_BODY_DETAIL = "Request body is missing or could not be parsed";


    Map<String, String> extractFieldErrors(BindingResult bindingResult) {
        return bindingResult.getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> resolveFieldErrorMessage(fieldError, bindingResult),
                        (existing, _) -> existing,
                        LinkedHashMap::new
                ));
    }

    String formatTypeMismatch(Class<?> targetType) {
        if (targetType == null) {
            return "Invalid value";
        }
        if (targetType.isEnum()) {
            return "Invalid value. Allowed values: " + formatEnumValues(targetType);
        }
        return "Invalid value: expected " + formatTargetType(targetType);
    }

    String resolveMalformedBodyDetail(Throwable cause) {
        if (cause instanceof InvalidFormatException invalidFormat) {
            final String field = extractFieldPath(invalidFormat.getPath());
            final String expectedType = formatTargetType(invalidFormat.getTargetType());

            if (!field.isEmpty()) {
                return "Invalid value for field '%s': expected %s".formatted(field, expectedType);
            }
            return "Invalid value: expected %s".formatted(expectedType);
        }

        if (cause instanceof MismatchedInputException mismatched) {
            final String field = extractFieldPath(mismatched.getPath());

            if (!field.isEmpty()) {
                return "Invalid or missing value for field '%s'".formatted(field);
            }
        }

        return DEFAULT_MALFORMED_BODY_DETAIL;
    }

    static String resolveFieldErrorMessage(FieldError fieldError, BindingResult bindingResult) {
        if (fieldError.isBindingFailure()) {
            return formatTypeMismatch(resolveTargetType(fieldError, bindingResult));
        }
        return fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value";
    }

    private Class<?> resolveTargetType(FieldError fieldError, BindingResult bindingResult) {
        if (fieldError.contains(TypeMismatchException.class)) {
            return fieldError.unwrap(TypeMismatchException.class).getRequiredType();
        }
        return bindingResult.getFieldType(fieldError.getField());
    }

    private String extractFieldPath(List<JacksonException.Reference> path) {
        if (path == null || path.isEmpty()) {
            return "";
        }

        final StringBuilder sb = new StringBuilder();

        for (JacksonException.Reference reference : path) {
            if (reference.getPropertyName() != null) {
                if (!sb.isEmpty()) {
                    sb.append('.');
                }
                sb.append(reference.getPropertyName());
            } else if (reference.getIndex() >= 0) {
                sb.append('[').append(reference.getIndex()).append(']');
            }
        }

        return sb.toString();
    }

    private String formatTargetType(Class<?> targetType) {
        if (targetType == null) {
            return "a valid value";
        }
        if (targetType.isEnum()) {
            return "one of [" + formatEnumValues(targetType) + "]";
        }
        if (Number.class.isAssignableFrom(targetType) || targetType == long.class || targetType == int.class) {
            return "a number";
        }
        if (targetType == Boolean.class || targetType == boolean.class) {
            return "a boolean";
        }
        return targetType.getSimpleName();
    }

    private String formatEnumValues(Class<?> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants())
                .map(c -> ((Enum<?>) c).name().toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(", "));
    }
}
