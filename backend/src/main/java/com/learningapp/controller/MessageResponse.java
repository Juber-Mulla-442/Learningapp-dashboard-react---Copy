package com.learningapp.controller;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

/**
 * The error body the API returns for a rejected request.
 *
 * <p>Most failures answer with a single {@code message}. A validation failure also carries a
 * {@code fieldErrors} object naming the fields that were rejected. The type is only used to
 * describe that shape in the generated documentation; the responses themselves are produced by
 * the global exception handler.
 */
@Schema(name = "ErrorResponse", description = "The reason a request was rejected")
public class MessageResponse {

    @Schema(description = "A readable description of what went wrong", example = "title is required.")
    private String message;

    @Schema(description = "The fields that were rejected, present on a validation failure")
    private Map<String, String> fieldErrors;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}
