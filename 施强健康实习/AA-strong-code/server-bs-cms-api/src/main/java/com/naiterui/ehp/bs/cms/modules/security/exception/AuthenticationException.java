package com.naiterui.ehp.bs.cms.modules.security.exception;

public class AuthenticationException extends RuntimeException {

    private static final long serialVersionUID = -7095146522706931588L;

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }

}
