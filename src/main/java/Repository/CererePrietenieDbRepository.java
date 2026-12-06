package Repository;

import Domain.CererePrietenie;
import Domain.FriendRequestStatus;
import Domain.Utilizator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Repository implementation for {@link CererePrietenie} entities backed by PostgreSQL.
 */
public class CererePrietenieDbRepository implements Repository<Long, CererePrietenie> {
    private final String url;
    private final String user;
    private final String password;

    /**
     * Constructs a new CererePrietenieDbRepository.
     *
     * @param url      the database connection URL
     * @param user     the database username
     * @param password the database password
     */
    public CererePrietenieDbRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private CererePrietenie extractEntity(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");

        Utilizator fromUser = new Utilizator(
                rs.getString("from_first_name"),
                rs.getString("from_last_name")
        );
        fromUser.setId(rs.getLong("from_id"));

        Utilizator toUser = new Utilizator(
                rs.getString("to_first_name"),
                rs.getString("to_last_name")
        );
        toUser.setId(rs.getLong("to_id"));

        FriendRequestStatus status = FriendRequestStatus.valueOf(rs.getString("status"));
        LocalDateTime date = rs.getTimestamp("date").toLocalDateTime();

        CererePrietenie request = new CererePrietenie(fromUser, toUser, status, date);
        request.setId(id);
        return request;
    }

    private static final String BASE_SELECT_SQL = """
            SELECT fr.id, fr.from_id, fr.to_id, fr.status, fr.date,
                   u1.first_name AS from_first_name, u1.last_name AS from_last_name,
                   u2.first_name AS to_first_name, u2.last_name AS to_last_name
            FROM friend_requests fr
            JOIN users u1 ON fr.from_id = u1.id
            JOIN users u2 ON fr.to_id = u2.id
            """;

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<CererePrietenie> findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Friend request ID must not be null.");
        }
        String sql = BASE_SELECT_SQL + " WHERE fr.id = ?";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extractEntity(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while finding friend request: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     *
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<CererePrietenie> findAll() {
        List<CererePrietenie> requests = new ArrayList<>();
        String sql = BASE_SELECT_SQL + " ORDER BY fr.date DESC, fr.id DESC";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                requests.add(extractEntity(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while retrieving friend requests: " + e.getMessage(), e);
        }
        return requests;
    }

    /**
     * Saves a new friendship request into the database and sets its generated ID.
     *
     * @param entity the friendship request to save
     * @return {@link Optional#empty()} if saved successfully
     * @throws IllegalArgumentException if entity or its fields are null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<CererePrietenie> save(CererePrietenie entity) {
        if (entity == null || entity.getFrom() == null || entity.getTo() == null
                || entity.getStatus() == null || entity.getDate() == null) {
            throw new IllegalArgumentException("Friend request and its fields must not be null.");
        }
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, entity.getFrom().getId());
            ps.setLong(2, entity.getTo().getId());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));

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
            throw new RepositoryException("Database error while saving friend request: " + e.getMessage(), e);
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
    public Optional<CererePrietenie> delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Friend request ID must not be null.");
        }
        Optional<CererePrietenie> existing = findOne(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? existing : Optional.empty();

        } catch (SQLException e) {
            throw new RepositoryException("Database error while deleting friend request: " + e.getMessage(), e);
        }
    }

    /**
     * Updates the status (and date) of an existing friendship request.
     *
     * @param entity the friendship request with updated status
     * @return {@link Optional#empty()} if updated successfully, otherwise {@code Optional.of(entity)}
     * @throws IllegalArgumentException if entity or its ID is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<CererePrietenie> update(CererePrietenie entity) {
        if (entity == null || entity.getId() == null || entity.getStatus() == null) {
            throw new IllegalArgumentException("Friend request, ID, and status must not be null.");
        }
        String sql = "UPDATE friend_requests SET status = ?, date = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, entity.getStatus().name());
            ps.setTimestamp(2, Timestamp.valueOf(entity.getDate()));
            ps.setLong(3, entity.getId());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? Optional.empty() : Optional.of(entity);

        } catch (SQLException e) {
            throw new RepositoryException("Database error while updating friend request: " + e.getMessage(), e);
        }
    }
}