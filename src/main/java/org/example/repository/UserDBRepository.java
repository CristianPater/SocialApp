package org.example.repository;

import org.example.exceptions.RepositoryException;
import org.example.models.User;
import org.example.service.validator.Validator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDBRepository implements Repository<Integer, User> {

    private final Validator<User> validator;
    private final String url;
    private final String user;
    private final String password;

    public UserDBRepository(Validator<User> validator,
                            String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private User toUser(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("name"), rs.getString("password"));
    }

    @Override
    public Optional<User> findOne(Integer id) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        String sql = "SELECT id, name, password FROM users WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read user " + id, e);
        }
    }

    @Override
    public Iterable<User> findAll() {
        String sql = "SELECT id, name, password FROM users ORDER BY id";
        List<User> users = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                users.add(toUser(rs));
            return users;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read users", e);
        }
    }

    @Override
    public Optional<User> save(User entity) {
        if (entity == null)
            throw new IllegalArgumentException("entity must not be null");
        validator.validate(entity);
        String sql = "INSERT INTO users (id, name, password) VALUES (?, ?, ?) "
                + "ON CONFLICT (id) DO NOTHING";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, entity.getId());
            ps.setString(2, entity.getName());
            ps.setString(3, entity.getPassword());
            return ps.executeUpdate() == 0 ? Optional.of(entity) : Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save user " + entity.getName(), e);
        }
    }

    @Override
    public Optional<User> delete(Integer id) {
        Optional<User> existing = findOne(id);      // also checks id != null
        if (existing.isEmpty())
            return existing;
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return existing;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot delete user " + id, e);
        }
    }

    @Override
    public Optional<User> update(User entity) {
        if (entity == null)
            throw new IllegalArgumentException("entity must not be null");
        validator.validate(entity);
        String sql = "UPDATE users SET name = ?, password = ? WHERE id = ?";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entity.getName());
            ps.setString(2, entity.getPassword());
            ps.setInt(3, entity.getId());
            return ps.executeUpdate() == 0 ? Optional.of(entity) : Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot update user " + entity.getId(), e);
        }
    }

    @Override
    public List<User> findPage(int page, int size) {
        String sql = "SELECT id, name, password FROM users ORDER BY id LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, size);
            ps.setInt(2, page * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    users.add(toUser(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read users page " + page, e);
        }
    }

    @Override
    public long count() {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new RepositoryException("Cannot count users", e);
        }
    }
}