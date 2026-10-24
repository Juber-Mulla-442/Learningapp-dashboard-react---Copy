package com.learningapp.controller;

import org.springframework.http.ResponseEntity;

/**
 * Shared response helpers for the controller layer.
 *
 * <p>Every endpoint answers with one of three statuses: {@code 200 OK} for a read or an update,
 * {@code 201 Created} for a new record and {@code 204 No Content} for a removal. These helpers
 * name those three cases once, so the controllers describe the endpoint rather than the status
 * code. The bodies and the status codes they produce are the same as before.
 */
public abstract class BaseController {

    /**
     * Answers with {@code 200 OK} and the supplied body.
     */
    protected <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok(body);
    }

    /**
     * Answers with {@code 201 Created} and the supplied body.
     */
    protected <T> ResponseEntity<T> created(T body) {
        return ResponseEntity.status(201).body(body);
    }

    /**
     * Answers with {@code 204 No Content} and no body.
     */
    protected ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }
}
