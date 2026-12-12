package dev.vitalii.dtekmonitor.web.exception;

import dev.vitalii.dtekmonitor.core.exception.*;
import dev.vitalii.dtekmonitor.integration.dtek.exception.DtekException;
import dev.vitalii.dtekmonitor.security.InvalidRefreshTokenException;
import dev.vitalii.dtekmonitor.security.RefreshTokenCookieFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.JacksonException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String VALIDATION_FAILED = "Validation Failed";

    private final RefreshTokenCookieFactory refreshTokenCookieFactory;


    @ExceptionHandler(NotificationSubscriptionAlreadyExistsException.class)
    public ProblemDetail handleNotificationSubscriptionAlreadyExistsException(NotificationSubscriptionAlreadyExistsException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                .title("Notification Subscription Already Exists")
                .detail(e.getMessage())
                .addProperty("userAddressId", e.getUserAddressId())
                .addProperty("userNotificationChannelId", e.getUserNotificationChannelId())
                .build();
    }

    @ExceptionHandler(NotificationChannelUnavailableException.class)
    public ProblemDetail handleNotificationChannelUnavailableException(NotificationChannelUnavailableException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                .title("Notification Channel Unavailable")
                .detail(e.getMessage())
                .addProperty("channelCode", e.getChannelCode())
                .build();
    }

    @ExceptionHandler(InvalidNotificationChannelConfigException.class)
    public ProblemDetail handleInvalidNotificationChannelConfigException(InvalidNotificationChannelConfigException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .title("Invalid Notification Channel Config")
                .detail(e.getMessage())
                .build();
    }

    @ExceptionHandler(UserNotificationChannelAlreadyExistsException.class)
    public ProblemDetail handleUserNotificationChannelAlreadyExistsException(UserNotificationChannelAlreadyExistsException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                .title("Notification Channel Already Exists")
                .detail(e.getMessage())
                .addProperty("channelCode", e.getChannelCode())
                .addProperty("destinationKey", e.getDestinationKey())
                .build();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        final ConstraintViolationException cve = IntegrityErrorDetailResolver.findConstraintViolation(e);
        final String sqlState = cve != null ? cve.getSQLState() : null;
        final String constraint = cve != null ? cve.getConstraintName() : null;

        log.warn("Data integrity violation: sqlState={}, constraint={}", sqlState, constraint, e);

        return switch (sqlState) {
            case SqlStates.UNIQUE_VIOLATION -> ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                    .title("Data Conflict")
                    .detail("The request conflicts with existing data.")
                    .build();

            case SqlStates.FOREIGN_KEY_VIOLATION -> ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                    .title("Reference Constraint Violation")
                    .detail("The referenced resource does not exist or is currently in use.")
                    .build();

            case null, default -> ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                    .title("Data Constraint Violation")
                    .detail("The request violates a data constraint.")
                    .build();
        };
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleHandlerMethodValidationException(HandlerMethodValidationException e) {
        final Map<String, String> errors = new LinkedHashMap<>();

        e.getParameterValidationResults().forEach(result -> {
            final String paramName = result.getMethodParameter().getParameterName();
            final String message = result.getResolvableErrors().stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(", "));
            errors.put(paramName != null ? paramName : "parameter", message);
        });

        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .title(VALIDATION_FAILED)
                .detail("Error in parameters: " + String.join(", ", errors.keySet()))
                .addErrors(errors)
                .build();
    }

    @ExceptionHandler(DtekIntegrationException.class)
    public ProblemDetail handleIntegrationException(DtekIntegrationException e) {
        return ProblemDetailBuilder.forStatus(e.getStatus())
                .title("DTEK Integration service failed")
                .detail(e.getMessage())
                .build();
    }

    @ExceptionHandler(DuplicateUserAddressException.class)
    public ProblemDetail handleDuplicateUserAddressException(DuplicateUserAddressException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                .title("Duplicate UserAddress")
                .detail(e.getMessage())
                .addProperty("streetId", e.getStreetId())
                .addProperty("building", e.getBuilding())
                .build();
    }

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
        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .detail("The request contains invalid parameters")
                .title(VALIDATION_FAILED)
                .addProperty("invalidParams", RequestErrorDetailResolver.extractFieldErrors(e.getBindingResult()))
                .build();
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        final Map<String, String> errors = Map.of(
                e.getName(),
                RequestErrorDetailResolver.formatTypeMismatch(e.getRequiredType())
        );

        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .title(VALIDATION_FAILED)
                .detail("The request contains invalid parameters")
                .addErrors(errors)
                .build();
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
                .detail(RequestErrorDetailResolver.resolveMalformedBodyDetail(e.getCause()))
                .build();
    }

    @ExceptionHandler({
            ErrorResponseException.class,
            NoResourceFoundException.class,
            HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ProblemDetail> handleErrorResponse(ErrorResponse e) {
        final ProblemDetail body = e.getBody();

        body.setProperty("timestamp", Instant.now());

        return ResponseEntity
                .status(e.getStatusCode())
                .headers(e.getHeaders())
                .body(body);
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
