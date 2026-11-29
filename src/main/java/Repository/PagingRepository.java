package Repository;

import Domain.Entity;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Repository interface supporting paginated queries.
 *
 * @param <ID> the type of entity identifier
 * @param <E>  the entity type
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Retrieves a single page of entities.
     *
     * @param pageable pagination parameters (page number and page size)
     * @return a Page containing the requested slice of entities and total element count
     */
    Page<E> findAllOnPage(Pageable pageable);
}