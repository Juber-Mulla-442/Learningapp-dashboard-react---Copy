package com.learningapp.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Builds the exception for a record that does not exist.
     *
     * <p>The wording is the wording the services produced before, so the message a client sees is
     * unchanged: the name of the record, then {@code " not found with id "}, then the identifier
     * that was looked up.
     *
     * @param resourceName the name of the record, for example {@code "Course"}
     * @param id           the identifier that was looked up
     */
    public static ResourceNotFoundException notFound(String resourceName, Long id) {
        return new ResourceNotFoundException(resourceName + " not found with id " + id);
    }
}
