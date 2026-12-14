package org.example.repository;

import org.example.exceptions.RepositoryException;
import org.example.models.Friendship;
import org.example.service.validator.Validator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FriendshipDBRepository implements Repository<Integer, Friendship> {

    private final Validator<Friendship> validator;
    private final String url;
    private final String user;
    private final String password;

    public FriendshipDBRepository(Validator<Friendship> validator,
                                  String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private Friendship toFriendship(ResultSet rs) throws SQLException {
        return new Friendship(rs.getInt("id"), rs.getInt("user_id1"), rs.getInt("user_id2"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }

    @Override
    public Optional<Friendship> findOne(Integer id) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        String sql = "SELECT id, user_id1, user_id2, created_at FROM friendships WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toFriendship(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read friendship " + id, e);
        }
    }

    @Override
    public Iterable<Friendship> findAll() {
        String sql = "SELECT id, user_id1, user_id2, created_at FROM friendships ORDER BY id";
        List<Friendship> result = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                result.add(toFriendship(rs));
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read friendships", e);
        }
    }

    @Override
    public Optional<Friendship> save(Friendship entity) {
        if (entity == null)
            throw new IllegalArgumentException("entity must not be null");
        validator.validate(entity);
        String sql = "INSERT INTO friendships (id, user_id1, user_id2, created_at) "
                + "VALUES (?, ?, ?, ?) ON CONFLICT (id) DO NOTHING";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, entity.getId());
            ps.setInt(2, entity.getUserId1());
            ps.setInt(3, entity.getUserId2());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getCreatedAt()));
            return ps.executeUpdate() == 0 ? Optional.of(entity) : Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save friendship " + entity.getId(), e);
        }
    }

    @Override
    public Optional<Friendship> delete(Integer id) {
        Optional<Friendship> existing = findOne(id);
        if (existing.isEmpty())
            return existing;
        String sql = "DELETE FROM friendships WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return existing;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot delete friendship " + id, e);
        }
    }
}