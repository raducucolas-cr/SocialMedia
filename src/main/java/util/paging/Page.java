package util.paging;

/**
 * Represents a single page of elements along with the total count across all pages.
 *
 * @param <E> the type of elements on the page
 */
public class Page<E> {
    private final Iterable<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * Constructs a new Page instance.
     *
     * @param elementsOnPage        the elements belonging to the current page
     * @param totalNumberOfElements total number of elements available in the data source
     */
    public Page(Iterable<E> elementsOnPage, int totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * @return an Iterable containing the elements on this page
     */
    public Iterable<E> getElementsOnPage() {
        return elementsOnPage;
    }

    /**
     * @return the total number of elements across all pages
     */
    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}