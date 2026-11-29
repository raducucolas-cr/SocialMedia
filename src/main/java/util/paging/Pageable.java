package util.paging;

/**
 * Encapsulates pagination parameters (zero-based page index and page size).
 */
public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    /**
     * Constructs a new Pageable instance.
     *
     * @param pageNumber zero-based index of the requested page
     * @param pageSize   maximum number of elements per page
     */
    public Pageable(int pageNumber, int pageSize) {
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * @return the zero-based page number
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * @return the number of elements per page
     */
    public int getPageSize() {
        return pageSize;
    }
}