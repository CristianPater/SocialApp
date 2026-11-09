package org.example.exceptions;

public class ServiceException extends SocialNetworkException {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}