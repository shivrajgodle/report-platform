package com.shiv.report_platform.exception;

/** export-service answered, but with an error status. Mapped to HTTP 502. */
public class ExportFailedException extends RuntimeException {
    public ExportFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}