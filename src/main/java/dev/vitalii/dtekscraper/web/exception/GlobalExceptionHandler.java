package dev.vitalii.dtekscraper.web.exception;

import dev.vitalii.dtekscraper.core.exception.DuplicateUserEmailException;
import dev.vitalii.dtekscraper.core.exception.InvalidGroupNameException;
import dev.vitalii.dtekscraper.core.exception.NotFoundException;
import dev.vitalii.dtekscraper.integration.exception.DtekException;
import dev.vitalii.dtekscraper.security.InvalidRefreshTokenException;
import dev.vitalii.dtekscraper.security.RefreshTokenCookieFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.JacksonException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final RefreshTokenCookieFactory refreshTokenCookieFactory;


    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRefreshTokenException(InvalidRefreshTokenException e) {
        log.warn("Invalid refresh token: {}", e.getMessage());

        final ProblemDetail problem = ProblemDetailBuilder.forStatus(HttpStatus.UNAUTHORIZED)
                .title("Invalid Refresh Token")
                .detail("Refresh token is missing, invalid, or expired")
                .build();

        final ResponseCookie clearedCookie = refreshTokenCookieFactory.clear();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.SET_COOKIE, clearedCookie.toString())
                .body(problem);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        final BindingResult bindingResult = e.getBindingResult();
        final Map<String, String> errors = bindingResult
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> resolveFieldErrorMessage(fieldError, bindingResult),
                        (existing, _) -> existing, // keeps first message if multiple errors on same field
                        LinkedHashMap::new
                ));

        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .detail("The request contains invalid parameters")
                .title("Validation Failed")
                .addProperty("invalidParams", errors)
                .build();
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        final Map<String, String> errors = Map.of(
                e.getName(),
                formatTypeMismatchMessage(e.getRequiredType())
        );

        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .title("Validation Failed")
                .detail("The request contains invalid parameters")
                .addProperty("invalidParams", errors)
                .build();
    }

    private String resolveFieldErrorMessage(FieldError fieldError, BindingResult bindingResult) {
        if (fieldError.isBindingFailure()) {
            return formatTypeMismatchMessage(resolveTargetType(fieldError, bindingResult));
        }
        return fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value";
    }

    private Class<?> resolveTargetType(FieldError fieldError, BindingResult bindingResult) {
        if (fieldError.contains(TypeMismatchException.class)) {
            return fieldError.unwrap(TypeMismatchException.class).getRequiredType();
        }
        return bindingResult.getFieldType(fieldError.getField());
    }

    private String formatTypeMismatchMessage(Class<?> targetType) {
        if (targetType != null && targetType.isEnum()) {
            final String allowed = Arrays.stream(targetType.getEnumConstants())
                    .map(c -> ((Enum<?>) c).name().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining(", "));
            return "Invalid value. Allowed values: " + allowed;
        }
        return "Invalid value";
    }

    @ExceptionHandler(JacksonException.class)
    public ProblemDetail handleJacksonException(JacksonException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_GATEWAY)
                .detail("Failed to parse data from the external provider.")
                .title("Upstream Integration Error")
                .build();
    }

    @ExceptionHandler(InvalidGroupNameException.class)
    public ProblemDetail handleInvalidGroupNameException(InvalidGroupNameException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .detail(e.getMessage())
                .title("Invalid Outage Group")
                .addProperty("requestedGroup", e.getRequestedGroup())
                .addProperty("availableGroups", e.getAvailableGroups())
                .build();
    }

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFoundException(NotFoundException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.NOT_FOUND)
                .detail(e.getMessage())
                .title(e.getResourceName() + " Not Found")
                .build();
    }

    @ExceptionHandler(DuplicateUserEmailException.class)
    public ProblemDetail handleDuplicateUserEmailException(DuplicateUserEmailException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                .detail(e.getMessage())
                .title("Duplicate User Email")
                .addProperty("email", e.getEmail())
                .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDeniedException(AccessDeniedException e) {
        throw e;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(AuthenticationException e) {
        log.warn("Authentication failed: {}", e.getMessage());

        return ProblemDetailBuilder.forStatus(HttpStatus.UNAUTHORIZED)
                .title("Unauthorized")
                .detail("Invalid email or password")
                .build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .title("Malformed Request Body")
                .detail("Request body is missing or could not be parsed")
                .build();
    }

    @ExceptionHandler({
            ErrorResponseException.class,
            NoResourceFoundException.class,
            HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class,
            MissingServletRequestParameterException.class
    })
    public ProblemDetail handleErrorResponse(Exception e) {
        return ((ErrorResponse) e).getBody();
    }

    @ExceptionHandler(DtekException.class)
    public ProblemDetail handleDtekException(DtekException e) {
        log.warn("DTEK upstream failure (status={}): {}", e.getHttpStatus(), e.getMessage());
        log.debug("DTEK upstream failure details", e);

        final HttpStatus responseStatus = e.getHttpStatus() == HttpStatus.SERVICE_UNAVAILABLE
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.BAD_GATEWAY;

        return ProblemDetailBuilder.forStatus(responseStatus)
                .title("Upstream Service Unavailable")
                .detail("DTEK upstream service is currently unavailable. Please try again later.")
                .build();
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception e) {
        log.error("Unhandled exception", e);

        return ProblemDetailBuilder.forStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .title("Internal Server Error")
                .detail("An unexpected error occurred")
                .build();
    }
}
