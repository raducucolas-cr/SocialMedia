package Repository;

import Domain.Entity;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Interfață generică pentru operațiile CRUD din repository.
 *
 * @param <ID> tipul identificatorului entității
 * @param <E>  tipul entității care extinde {@link Entity}
 */
public interface Repository<ID, E extends Entity<ID>> {

    /**
     * Caută o entitate după identificatorul unic.
     *
     * @param id identificatorul entității căutate
     * @return un {@link Optional} ce conține entitatea găsita sau {@link Optional#empty()}
     */
    Optional<E> findOne(ID id);

    /**
     * Returnează toate entitățile din repository.
     *
     * @return un {@link Iterable} cu toate entitățile
     */
    Iterable<E> findAll();

    /**
     * Salvează o entitate nouă.
     *
     * @param entity entitatea de salvat
     * @return un {@link Optional#empty()} dacă salvarea a reușit, sau {@link Optional} cu entitatea dacă ID-ul există
     */
    Optional<E> save(E entity);

    /**
     * Șterge entitatea cu identificatorul specificat.
     *
     * @param id identificatorul entității
     * @return un {@link Optional} cu entitatea ștersă sau {@link Optional#empty()}
     */
    Optional<E> delete(ID id);

    /**
     * Actualizează o entitate existentă.
     *
     * @param entity entitatea cu date noi
     * @return un {@link Optional#empty()} dacă actualizarea a reușit, sau {@link Optional} cu entitatea dacă nu există
     */
    Optional<E> update(E entity);

    /**
     * Metodă implicită (default) pentru filtrarea entităților utilizând un Predicate.
     *
     * @param filter predicatul (condiția) folosite pentru filtrare
     * @return lista entităților care respectă condiția
     */
    default List<E> findAll(Predicate<E> filter) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(filter)
                .collect(Collectors.toList());
    }
}