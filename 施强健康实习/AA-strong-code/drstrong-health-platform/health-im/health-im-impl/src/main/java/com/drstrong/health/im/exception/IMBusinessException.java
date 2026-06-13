package com.drstrong.health.im.exception;

public class IMBusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected String message;

    public IMBusinessException(String message)
    {
        this.message = message;
    }

    public IMBusinessException(String message, Throwable e)
    {
        super(message, e);
        this.message = message;
    }

    @Override
    public String getMessage()
    {
        return message;
    }
}
