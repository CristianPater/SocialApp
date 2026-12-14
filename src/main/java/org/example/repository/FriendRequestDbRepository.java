package org.example.repository;

import org.example.exceptions.RepositoryException;
import org.example.models.FriendRequest;
import org.example.models.RequestStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FriendRequestDbRepository implements Repository<Long, FriendRequest> {

    private final String url;
    private final String user;
    private final String password;

    public FriendRequestDbRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private FriendRequest toRequest(ResultSet rs) throws SQLException {
        return new FriendRequest(
                rs.getLong("id"),
                rs.getInt("from_id"),
                rs.getInt("to_id"),
                RequestStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("date").toLocalDateTime());
    }

    @Override
    public Optional<FriendRequest> findOne(Long id) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        String sql = "SELECT id, from_id, to_id, status, date FROM friend_requests WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toRequest(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read friend request " + id, e);
        }
    }

    @Override
    public Iterable<FriendRequest> findAll() {
        String sql = "SELECT id, from_id, to_id, status, date FROM friend_requests ORDER BY id";
        List<FriendRequest> result = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                result.add(toRequest(rs));
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read friend requests", e);
        }
    }

    /** The id of the given entity is ignored: PostgreSQL generates it. */
    @Override
    public Optional<FriendRequest> save(FriendRequest entity) {
        if (entity == null)
            throw new IllegalArgumentException("entity must not be null");
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, entity.getFrom());
            ps.setInt(2, entity.getTo());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            ps.executeUpdate();
            return Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save friend request", e);
        }
    }

    @Override
    public Optional<FriendRequest> update(FriendRequest entity) {
        if (entity == null)
            throw new IllegalArgumentException("entity must not be null");
        String sql = "UPDATE friend_requests SET status = ? WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entity.getStatus().name());
            ps.setLong(2, entity.getId());
            return ps.executeUpdate() == 0 ? Optional.of(entity) : Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot update friend request " + entity.getId(), e);
        }
    }

    @Override
    public Optional<FriendRequest> delete(Long id) {
        Optional<FriendRequest> existing = findOne(id);
        if (existing.isEmpty())
            return existing;
        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            return existing;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot delete friend request " + id, e);
        }
    }
}
