package Repository;

import Domain.Utilizator;
import Domain.Validator;
import util.paging.Page;
import util.paging.Pageable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Repository implementation for {@link Utilizator} entities backed by PostgreSQL.
 */
public class UtilizatorDbRepository implements PagingRepository<Long, Utilizator> {
    private final Validator<Utilizator> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Constructs a new UtilizatorDbRepository.
     *
     * @param validator the validator for user entities
     * @param url       the database connection URL
     * @param user      the database username
     * @param password  the database password
     */
    public UtilizatorDbRepository(Validator<Utilizator> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<Utilizator> findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }
        String sql = "SELECT id, first_name, last_name FROM users WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilizator u = new Utilizator(
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                    u.setId(rs.getLong("id"));
                    return Optional.of(u);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while finding user: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<Utilizator> findAll() {
        List<Utilizator> users = new ArrayList<>();
        String sql = "SELECT id, first_name, last_name FROM users ORDER BY id ASC";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Utilizator u = new Utilizator(
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
                u.setId(rs.getLong("id"));
                users.add(u);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while retrieving all users: " + e.getMessage(), e);
        }
        return users;
    }

    /**
     * Saves a new user into the database and sets the auto-generated ID on the entity.
     *
     * @param entity the user entity to save
     * @return {@link Optional#empty()} if saved successfully
     * @throws IllegalArgumentException if entity is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<Utilizator> save(Utilizator entity) {
        if (entity == null) {
            throw new IllegalArgumentException("User entity must not be null.");
        }
        validator.validate(entity);
        String sql = "INSERT INTO users (first_name, last_name) VALUES (?, ?)";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        entity.setId(generatedKeys.getLong(1));
                    }
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while saving user: " + e.getMessage(), e);
        }
        return Optional.of(entity);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<Utilizator> delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }
        Optional<Utilizator> existing = findOne(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? existing : Optional.empty();

        } catch (SQLException e) {
            throw new RepositoryException("Database error while deleting user: " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if entity or its ID is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<Utilizator> update(Utilizator entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("User entity and its ID must not be null.");
        }
        validator.validate(entity);
        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setLong(3, entity.getId());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? Optional.empty() : Optional.of(entity);

        } catch (SQLException e) {
            throw new RepositoryException("Database error while updating user: " + e.getMessage(), e);
        }

    }

    /**
     * Counts the total number of users in the database using an existing connection.
     *
     * @param connection active JDBC connection
     * @return total number of users
     * @throws SQLException if a database access error occurs
     */
    private int count(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) AS count FROM users";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("count");
            }
            return 0;
        }
    }

    /**
     * Fetches a single page of users ordered by ID.
     *
     * @param connection active JDBC connection
     * @param pageable   pagination parameters
     * @return list of users on the requested page
     * @throws SQLException if a database access error occurs
     */
    private List<Utilizator> findAllOnPage(Connection connection, Pageable pageable) throws SQLException {
        List<Utilizator> usersOnPage = new ArrayList<>();
        String sql = "SELECT id, first_name, last_name FROM users ORDER BY id LIMIT ? OFFSET ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pageable.getPageSize());
            statement.setInt(2, pageable.getPageNumber() * pageable.getPageSize());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Utilizator u = new Utilizator(
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name")
                    );
                    u.setId(resultSet.getLong("id"));
                    usersOnPage.add(u);
                }
            }
        }
        return usersOnPage;
    }

    /**
     * Retrieves a paginated slice of users from the database.
     *
     * @param pageable pagination parameters (zero-based page number and page size)
     * @return a Page of Utilizator entities
     */
    @Override
    public Page<Utilizator> findAllOnPage(Pageable pageable) {
        if (pageable == null || pageable.getPageNumber() < 0 || pageable.getPageSize() <= 0) {
            throw new IllegalArgumentException("Invalid pagination parameters!");
        }
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            int totalUsers = count(connection);
            List<Utilizator> usersOnPage = totalUsers > 0
                    ? findAllOnPage(connection, pageable)
                    : new ArrayList<>();
            return new Page<>(usersOnPage, totalUsers);
        } catch (SQLException e) {
            throw new RepositoryException("Error while loading paginated users: " + e.getMessage(), e);
        }
    }
}