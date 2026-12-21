package com.careflow.repository;


import java.util.Collections;
import com.careflow.data.FileManager;
import com.careflow.exception.DataException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Identifiable;
import java.io.Serializable;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Generic file repository backed by FileManager's atomic temp-file replacement and backup.
 * It writes a candidate collection before publishing it in memory, so a failed write leaves
 * the repository's current contents untouched.
 */
public abstract class FileGenericRepository<T extends Identifiable<ID> & Serializable, ID extends Serializable>
        implements GenericRepository<T, ID> {
    private final FileManager<ArrayList<T>> store;
    private final List<T> entities;

    @SuppressWarnings("unchecked")
    protected FileGenericRepository(Path file) {
        Class<ArrayList<T>> listType = (Class<ArrayList<T>>) (Class<?>) ArrayList.class;
        this.store = new FileManager<>(file, listType);
        this.entities = store.exists() ? validateLoaded(store.load()) : new ArrayList<>();
    }

    @Override public synchronized Optional<T> findById(ID id) {
        if (id == null) return Optional.empty();
        for (T entity : entities) if (id.equals(entity.getId())) return Optional.of(entity);
        return Optional.empty();
    }

    @Override public synchronized List<T> findAll() { return Collections.unmodifiableList(new ArrayList<>(entities)); }

    @Override public synchronized void save(T entity) {
        if (entity == null || entity.getId() == null) throw new ValidationException("Entity and id are required.");
        ArrayList<T> next = new ArrayList<>(entities);
        int index = indexOf(entity.getId());
        if (index < 0) next.add(entity); else next.set(index, entity);
        persist(next);
    }

    @Override public synchronized boolean delete(ID id) {
        int index = indexOf(id);
        if (index < 0) return false;
        ArrayList<T> next = new ArrayList<>(entities);
        next.remove(index);
        persist(next);
        return true;
    }

    private int indexOf(ID id) {
        if (id == null) return -1;
        for (int i = 0; i < entities.size(); i++) if (id.equals(entities.get(i).getId())) return i;
        return -1;
    }

    private void persist(ArrayList<T> next) {
        store.save(next);
        entities.clear();
        entities.addAll(next);
    }

    private ArrayList<T> validateLoaded(ArrayList<T> loaded) {
        if (loaded == null) throw new DataException("Repository file contains no entity list.");
        ArrayList<T> copy = new ArrayList<>();
        for (T entity : loaded) {
            if (entity == null || entity.getId() == null) throw new DataException("Repository file contains an invalid entity.");
            for (T prior : copy)
                if (prior.getId().equals(entity.getId())) throw new DataException("Repository file contains duplicate id " + entity.getId());
            copy.add(entity);
        }
        return copy;
    }
}
