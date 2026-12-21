package com.careflow.repository;

import com.careflow.model.Identifiable;
import java.util.List;
import java.util.Optional;

/** Focused CRUD contract shared by repositories for identified domain entities. */
public interface GenericRepository<T extends Identifiable<ID>, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    void save(T entity);
    boolean delete(ID id);
}
