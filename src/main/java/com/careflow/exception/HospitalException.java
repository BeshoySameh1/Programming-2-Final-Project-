package com.careflow.exception;

public class HospitalException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public HospitalException(String message) { super(message); }
    public HospitalException(String message, Throwable cause) { super(message, cause); }
}
