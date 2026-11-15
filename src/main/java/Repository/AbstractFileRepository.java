package Repository;

import Domain.Entity;
import Domain.Validator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Repozitoriu abstract pentru fișiere text ce extinde InMemoryRepository și folosește Stream API.
 *
 * @param <ID> tipul identificatorului
 * @param <E>  tipul entității
 */
public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {
    private final String filename;

    public AbstractFileRepository(String filename, Validator<E> validator) {
        super(validator);
        this.filename = filename;
        loadData();
    }

    protected abstract E extractEntity(String line);
    protected abstract String createEntityAsString(E entity);

    private void loadData() {
        try {
            List<String> lines = Files.readAllLines(Paths.get(filename));
            IntStream.range(0, lines.size())
                    .forEach(i -> {
                        String line = lines.get(i).trim();
                        if (!line.isEmpty()) {
                            try {
                                E entity = extractEntity(line);
                                super.save(entity);
                            } catch (Exception e) {
                                System.err.println("Eroare la linia " + (i + 1) + ": " + e.getMessage());
                            }
                        }
                    });
        } catch (IOException e) {
            throw new RepositoryException("Eroare la citirea din fișierul " + filename, e);
        }
    }

    protected void writeToFile() {
        try {
            List<String> lines = entities.values().stream()
                    .map(this::createEntityAsString)
                    .collect(Collectors.toList());
            Files.write(Paths.get(filename), lines);
        } catch (IOException e) {
            throw new RepositoryException("Eroare la scrierea în fișierul " + filename, e);
        }
    }

    @Override
    public Optional<E> save(E entity) {
        Optional<E> result = super.save(entity);
        if (result.isEmpty()) {
            writeToFile();
        }
        return result;
    }

    @Override
    public Optional<E> delete(ID id) {
        Optional<E> result = super.delete(id);
        if (result.isPresent()) {
            writeToFile();
        }
        return result;
    }

    @Override
    public Optional<E> update(E entity) {
        Optional<E> result = super.update(entity);
        if (result.isEmpty()) {
            writeToFile();
        }
        return result;
    }
}