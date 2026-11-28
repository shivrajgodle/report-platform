package com.shiv.report_platform.exception;

/** export-service is down, unreachable or timed out. Mapped to HTTP 503. */
public class ExportUnavailableException extends RuntimeException {
    public ExportUnavailableException(String message, Throwable cause){
        super(message,cause);
    }
}
