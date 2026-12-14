package org.example.models;

import java.time.LocalDateTime;

public class Friendship extends Entity<Integer> {
    private final int userId1;
    private final int userId2;
    private final LocalDateTime createdAt;

    /** Creates a friendship dated now. */
    public Friendship(int id, int userId1, int userId2) {
        this(id, userId1, userId2, LocalDateTime.now());
    }

    public Friendship(int id, int userId1, int userId2, LocalDateTime createdAt) {
        super(id);
        this.userId1 = userId1;
        this.userId2 = userId2;
        this.createdAt = createdAt;
    }

    public int getUserId1() { return userId1; }
    public int getUserId2() { return userId2; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}