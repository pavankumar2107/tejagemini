package com.charter.payment.archive.persist.repository;

import java.util.Collection;

/**
 * Base Repository definition that is responsible for creating generic save, update, and delete methods for all
 * other repository implementations
 * @param <T>
 */
public interface BaseRepository<T> {

    /**
     * Performs either a persist() or a merge() depending on whether the input entity is already managed or not.
     * When a persist is performed, the entityManager persist the entity, calls flush(), and the newly persisted entity is returned.
     * When an merge() is performed, the entityManager merges the entity, calls flush(), and returns a new reference to the updated entity.
     * @param entity - the entity to persist or update
     * @param <S> - generic type used to represent any entity
     * @return a newly persisted entity or a new reference to an updated entity
     */
    public <S extends T> S save(S entity);

    /**
     * Performs a merge() on an input entity, updating fields that are not annotated with updateable = false.
     * @param entity - the entity to update
     * @param <S> - generic type used to represent any entity
     * @return a new reference to an updated entity
     */
    public <S extends T> S update(S entity);

    /**
     * Performs a remove() if the input entity is managed by the entityManager.
     * @param entity - the entity to remove
     */
    public void remove(T entity);

    /**
     * Performs a remove() if the input entities are managed by the entityManager.
     * @param entities - the entities to remove
     */
    public void remove(Collection<T> entities);

    /**
     * Performs a remove() if the input entities are managed by the entityManager.
     * @param entities - the entities to remove
     * @param batchDeleteSize - the maximum number of entities to delete per flush
     */
    public void remove(Collection<T> entities, int batchDeleteSize);
}
