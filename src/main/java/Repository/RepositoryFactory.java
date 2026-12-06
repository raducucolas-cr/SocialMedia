package Repository;

import Domain.Prietenie;
import Domain.Tuple;
import Domain.Utilizator;
import Domain.Validator;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Factory class that instantiates repositories based on configuration properties.
 */
public class RepositoryFactory {

    public enum RepositoryType {
        IN_MEMORY, FILE, DATABASE
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("src/main/resources/config.properties")) {
            props.load(fis);
        } catch (IOException e) {
            throw new RepositoryException("Could not load config.properties file: " + e.getMessage(), e);
        }
        return props;
    }

    /**
     * Creates the user repository configured in config.properties.
     *
     * @param validator user validator
     * @return configured user repository
     */
    public static Repository<Long, Utilizator> createUserRepository(Validator<Utilizator> validator) {
        Properties props = loadProperties();
        RepositoryType type = RepositoryType.valueOf(props.getProperty("repository.type", "IN_MEMORY").toUpperCase());

        Map<RepositoryType, Supplier<Repository<Long, Utilizator>>> map = new HashMap<>();
        map.put(RepositoryType.IN_MEMORY, () -> new InMemoryRepository<>(validator));
        map.put(RepositoryType.FILE, () -> new UtilizatorFileRepository(props.getProperty("users.file"), validator));
        map.put(RepositoryType.DATABASE, () -> new UtilizatorDbRepository(
                validator,
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password")
        ));

        return map.get(type).get();
    }

    /**
     * Creates the friendship repository configured in config.properties.
     *
     * @param validator friendship validator
     * @return configured friendship repository
     */
    public static Repository<Tuple<Long, Long>, Prietenie> createFriendshipRepository(Validator<Prietenie> validator) {
        Properties props = loadProperties();
        RepositoryType type = RepositoryType.valueOf(props.getProperty("repository.type", "IN_MEMORY").toUpperCase());

        Map<RepositoryType, Supplier<Repository<Tuple<Long, Long>, Prietenie>>> map = new HashMap<>();
        map.put(RepositoryType.IN_MEMORY, () -> new InMemoryRepository<>(validator));
        map.put(RepositoryType.FILE, () -> new PrietenieFileRepository(props.getProperty("friendships.file"), validator));
        map.put(RepositoryType.DATABASE, () -> new PrietenieDbRepository(
                validator,
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password")
        ));

        return map.get(type).get();
    }
    /**
     * Creates the friend request repository configured in config.properties.
     *
     * @return configured friend request repository
     */
    public static Repository<Long, Domain.CererePrietenie> createFriendRequestRepository() {
        Properties props = loadProperties();
        RepositoryType type = RepositoryType.valueOf(props.getProperty("repository.type", "IN_MEMORY").toUpperCase());

        if (type == RepositoryType.DATABASE) {
            return new CererePrietenieDbRepository(
                    props.getProperty("db.url"),
                    props.getProperty("db.user"),
                    props.getProperty("db.password")
            );
        }
        return new InMemoryRepository<>(entity -> {});
    }
}