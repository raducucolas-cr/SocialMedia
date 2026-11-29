package Repository;

import Domain.Prietenie;
import Domain.Tuple;
import Domain.Utilizator;
import Domain.Validator;
import util.paging.Page;
import util.paging.Pageable;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Repository implementation for {@link Prietenie} entities backed by PostgreSQL.
 */
public class PrietenieDbRepository implements Repository<Tuple<Long, Long>, Prietenie> {
    private final Validator<Prietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Constructs a new PrietenieDbRepository.
     *
     * @param validator the validator for friendship entities
     * @param url       the database connection URL
     * @param user      the database username
     * @param password  the database password
     */
    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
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
    public Optional<Prietenie> findOne(Tuple<Long, Long> id) {
        if (id == null) {
            throw new IllegalArgumentException("Friendship ID must not be null.");
        }
        long id1 = Math.min(id.getE1(), id.getE2());
        long id2 = Math.max(id.getE1(), id.getE2());
        String sql = "SELECT id1, id2, friends_from FROM friendships WHERE id1 = ? AND id2 = ?";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id1);
            ps.setLong(2, id2);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LocalDateTime friendsFrom = rs.getTimestamp("friends_from").toLocalDateTime();
                    return Optional.of(new Prietenie(rs.getLong("id1"), rs.getLong("id2"), friendsFrom));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while finding friendship: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<Prietenie> findAll() {
        List<Prietenie> friendships = new ArrayList<>();
        String sql = "SELECT id1, id2, friends_from FROM friendships";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                LocalDateTime friendsFrom = rs.getTimestamp("friends_from").toLocalDateTime();
                friendships.add(new Prietenie(rs.getLong("id1"), rs.getLong("id2"), friendsFrom));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while retrieving friendships: " + e.getMessage(), e);
        }
        return friendships;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if entity is null
     * @throws RepositoryException      if a database access error occurs or constraint is violated
     */
    @Override
    public Optional<Prietenie> save(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Friendship entity must not be null.");
        }
        validator.validate(entity);
        String sql = "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getId().getE1());
            ps.setLong(2, entity.getId().getE2());
            ps.setTimestamp(3, Timestamp.valueOf(entity.getDate()));

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? Optional.empty() : Optional.of(entity);

        } catch (SQLException e) {
            throw new RepositoryException("Database constraint or connection error while saving friendship: " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<Prietenie> delete(Tuple<Long, Long> id) {
        if (id == null) {
            throw new IllegalArgumentException("Friendship ID must not be null.");
        }
        Optional<Prietenie> existing = findOne(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        long id1 = Math.min(id.getE1(), id.getE2());
        long id2 = Math.max(id.getE1(), id.getE2());
        String sql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ?";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id1);
            ps.setLong(2, id2);
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? existing : Optional.empty();

        } catch (SQLException e) {
            throw new RepositoryException("Database error while deleting friendship: " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if entity is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<Prietenie> update(Prietenie entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("Friendship entity and ID must not be null.");
        }
        validator.validate(entity);
        String sql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(entity.getDate()));
            ps.setLong(2, entity.getId().getE1());
            ps.setLong(3, entity.getId().getE2());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? Optional.empty() : Optional.of(entity);

        } catch (SQLException e) {
            throw new RepositoryException("Database error while updating friendship: " + e.getMessage(), e);
        }
    }
    /**
     * Counts the total number of friends for a given user using an existing connection.
     *
     * @param connection active JDBC connection
     * @param userId     the ID of the user whose friends are counted
     * @return total number of friends
     * @throws SQLException if a database access error occurs
     */
    private int countFriends(Connection connection, Long userId) throws SQLException {
        String sql = "SELECT COUNT(*) AS count FROM friendships WHERE id1 = ? OR id2 = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("count");
                }
                return 0;
            }
        }
    }

    /**
     * Retrieves a paginated list of friends for a given user using a single SQL JOIN query.
     *
     * @param userId   the ID of the user whose friends are queried
     * @param pageable pagination parameters (zero-based page number and page size)
     * @return a Page containing the user's friends on the requested page and total friend count
     */
    public Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null!");
        }
        if (pageable == null || pageable.getPageNumber() < 0 || pageable.getPageSize() <= 0) {
            throw new IllegalArgumentException("Invalid pagination parameters!");
        }

        String sql = """
                SELECT u.id, u.first_name, u.last_name
                FROM friendships f
                JOIN users u ON (f.id1 = ? AND u.id = f.id2) OR (f.id2 = ? AND u.id = f.id1)
                ORDER BY u.id
                LIMIT ? OFFSET ?
                """;

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            int totalFriends = countFriends(connection, userId);
            List<Utilizator> friendsOnPage = new ArrayList<>();

            if (totalFriends > 0) {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, userId);
                    statement.setLong(2, userId);
                    statement.setInt(3, pageable.getPageSize());
                    statement.setInt(4, pageable.getPageNumber() * pageable.getPageSize());

                    try (ResultSet resultSet = statement.executeQuery()) {
                        while (resultSet.next()) {
                            Utilizator friend = new Utilizator(
                                    resultSet.getString("first_name"),
                                    resultSet.getString("last_name")
                            );
                            friend.setId(resultSet.getLong("id"));
                            friendsOnPage.add(friend);
                        }
                    }
                }
            }
            return new Page<>(friendsOnPage, totalFriends);
        } catch (SQLException e) {
            throw new RepositoryException("Error while loading paginated friends: " + e.getMessage(), e);
        }
    }
}