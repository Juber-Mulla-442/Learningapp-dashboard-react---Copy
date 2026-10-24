package com.learningapp.service;

import com.learningapp.exception.ResourceNotFoundException;

import java.util.Optional;

/**
 * Shared behaviour for the service layer.
 *
 * <p>The services all report a missing record the same way: a
 * {@link ResourceNotFoundException} whose message names the record and its identifier. That
 * pattern lived in every service as a repeated {@code orElseThrow} call, and it is kept here so
 * the wording stays consistent when a new service is added.
 */
public abstract class BaseService {

    /**
     * Returns the loaded record, or reports that it does not exist.
     *
     * @param result       the outcome of the lookup
     * @param resourceName the name of the record, used in the error message
     * @param id           the identifier that was looked up
     */
    protected <T> T requireFound(Optional<T> result, String resourceName, Long id) {
        return result.orElseThrow(() -> ResourceNotFoundException.notFound(resourceName, id));
    }
}
