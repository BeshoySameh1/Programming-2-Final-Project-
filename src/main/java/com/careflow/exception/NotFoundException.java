package com.careflow.exception;

/** A requested item does not exist. */
public class NotFoundException extends HospitalException {
    private static final long serialVersionUID = 1L;
    public NotFoundException(String message) { super(message); }
}
