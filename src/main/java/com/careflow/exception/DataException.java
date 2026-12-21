package com.careflow.exception;

public class DataException extends HospitalException {
    private static final long serialVersionUID = 1L;
    public DataException(String message) { super(message); }
    public DataException(String message, Throwable cause) { super(message, cause); }
}
