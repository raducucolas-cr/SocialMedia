package Repository;

import Domain.Prietenie;
import Domain.Tuple;
import Domain.Validator;

import java.time.LocalDateTime;

/**
 * File repository implementation for Prietenie entities.
 */
public class PrietenieFileRepository extends AbstractFileRepository<Tuple<Long, Long>, Prietenie> {

    /**
     * Constructor for PrietenieFileRepository.
     *
     * @param filename relative file path
     * @param validator entity validator
     */
    public PrietenieFileRepository(String filename, Validator<Prietenie> validator) {
        super(filename, validator);
    }

    @Override
    protected Prietenie extractEntity(String line) {
        String[] fields = line.split(";", -1);
        Long id1 = Long.parseLong(fields[0].trim());
        Long id2 = Long.parseLong(fields[1].trim());
        LocalDateTime date = LocalDateTime.parse(fields[2].trim());

        return new Prietenie(id1, id2, date);
    }

    @Override
    protected String createEntityAsString(Prietenie entity) {
        return entity.getId().getE1() + ";" + entity.getId().getE2() + ";" + entity.getDate().toString();
    }
}