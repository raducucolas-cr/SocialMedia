package Repository;

import Domain.Entity;
import Domain.EntityNotFoundException;
import Domain.Validator;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Implementare In-Memory a repozitoriului folosind Optional și excepții proprii.
 *
 * @param <ID> tipul identificatorului entității
 * @param <E>  tipul entității
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {
    private final Validator<E> validator;
    protected final Map<ID, E> entities = new HashMap<>();

    public InMemoryRepository(Validator<E> validator) {
        this.validator = validator;
    }

    @Override
    public Optional<E> findOne(ID id) {
        if (id == null) {
            throw new RepositoryException("ID-ul nu poate fi null!");
        }
        return Optional.ofNullable(entities.get(id));
    }

    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    @Override
    public Optional<E> save(E entity) {
        if (entity == null) {
            throw new RepositoryException("Entitatea nu poate fi nulă!");
        }
        validator.validate(entity);
        if (entities.containsKey(entity.getId())) {
            throw new DuplicateEntityException("Entitatea cu ID-ul " + entity.getId() + " există deja!");
        }
        entities.put(entity.getId(), entity);
        return Optional.empty();
    }

    @Override
    public Optional<E> delete(ID id) {
        if (id == null) {
            throw new RepositoryException("ID-ul nu poate fi null!");
        }
        if (!entities.containsKey(id)) {
            throw new EntityNotFoundException("Entitatea cu ID-ul " + id + " nu există pentru a fi ștearsă!");
        }
        return Optional.ofNullable(entities.remove(id));
    }

    @Override
    public Optional<E> update(E entity) {
        if (entity == null) {
            throw new RepositoryException("Entitatea nu poate fi nulă!");
        }
        validator.validate(entity);
        if (!entities.containsKey(entity.getId())) {
            throw new EntityNotFoundException("Entitatea cu ID-ul " + entity.getId() + " nu există pentru a fi modificată!");
        }
        entities.put(entity.getId(), entity);
        return Optional.empty();
    }
}