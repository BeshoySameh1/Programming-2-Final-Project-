package com.careflow.exception;

public class AccessDeniedException extends HospitalException {
    private static final long serialVersionUID = 1L;
    public AccessDeniedException(String message) { super(message); }
    public AccessDeniedException(String message, Throwable cause) { super(message, cause); }
}
