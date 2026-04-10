package com.alex.mcaia.exception;

public final class ApiUnavailableException extends AiServiceException {
    public ApiUnavailableException(String message) {
        super(message);
    }

    public ApiUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
