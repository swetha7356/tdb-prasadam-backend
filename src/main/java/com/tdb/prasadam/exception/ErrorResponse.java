package com.tdb.prasadam.exception;

import java.time.Instant;
import java.util.List;

/** The single JSON error body returned for every error. */
public record ErrorResponse(int status, String error, String message, List<FieldErrorDetail> details,
                            String path, Instant timestamp) {

    public record FieldErrorDetail(String field, String message) {
    }
}
