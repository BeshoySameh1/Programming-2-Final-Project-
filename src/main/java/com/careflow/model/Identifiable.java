package com.careflow.model;

/** A domain object with a stable identifier suitable for generic persistence. */
public interface Identifiable<ID> {
    ID getId();
}
