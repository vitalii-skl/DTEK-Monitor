package dev.vitalii.dtekmonitor.web.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProblemDetailBuilder {

    private final HttpStatus httpStatus;
    private String detail;
    private String title;
    private final Map<String, Object> properties = new LinkedHashMap<>();


    private ProblemDetailBuilder(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
        this.properties.put("timestamp", Instant.now());
    }

    public static ProblemDetailBuilder forStatus(HttpStatus httpStatus) {
        return new ProblemDetailBuilder(httpStatus);
    }

    public ProblemDetailBuilder detail(String detail) {
        this.detail = detail;
        return this;
    }

    public ProblemDetailBuilder title(String title) {
        this.title = title;
        return this;
    }

    public ProblemDetailBuilder addProperty(String key, Object value) {
        this.properties.put(key, value);
        return this;
    }

    public ProblemDetailBuilder addErrors(Map<String, String> errors) {
        this.properties.put("errors", errors);
        return this;
    }

    public ProblemDetail build() {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(this.httpStatus, this.detail);
        if (this.title != null) {
            problem.setTitle(this.title);
        }
        problem.setProperties(properties);
        return problem;
    }
}
