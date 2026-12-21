package com.careflow.model;

import java.io.Serializable;

public class Department implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;

    public Department(String id, String name) { this.id = id; this.name = name; }

    @Override public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override public String toString() { return name; }
}
