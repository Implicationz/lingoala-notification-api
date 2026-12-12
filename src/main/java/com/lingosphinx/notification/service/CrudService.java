package com.lingosphinx.notification.service;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CrudService<T> {
    T create(T entity);

    T readById(Long id);
    List<T> readAll();
    T update(Long id, T entity);
    void delete(Long id);

    // Override to look up an existing entity by its unique constraints.
    default Optional<T> findUnique(T entity) {
        return Optional.empty();
    }

    @Transactional
    default CreateResult<T> findOrCreate(T entity) {
        return findUnique(entity)
                .map(found -> new CreateResult<>(found, false))
                .orElseGet(() -> new CreateResult<>(create(entity), true));
    }
}
