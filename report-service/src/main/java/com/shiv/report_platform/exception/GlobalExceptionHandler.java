package com.shiv.report_platform.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * One place that turns exceptions into consistent JSON errors (RFC 7807 ProblemDetail).
 * Extending ResponseEntityExceptionHandler already handles validation errors (400)
 * and malformed JSON, so we only add our own exception.
 */
@RestControllerAdvice
public class GlobalExceptionHandler  extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ReportNotFoundException.class)
    public ProblemDetail handleNotFound(ReportNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ExportUnavailableException.class)
    public ProblemDetail handleExportUnavailable(ExportUnavailableException ex) {
        // 503 = "try again later", which is accurate for a dependency outage
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, "Export service is currently unavailable");
    }

    @ExceptionHandler(ExportFailedException.class)
    public ProblemDetail handleExportFailed(ExportFailedException ex) {
        // 502 = "a service I depend on gave a bad answer". Don't leak its internals.
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_GATEWAY, "Export failed in the export service");
    }
}
