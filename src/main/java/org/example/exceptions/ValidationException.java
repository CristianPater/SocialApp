package org.example.exceptions;

public class ValidationException extends SocialNetworkException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}