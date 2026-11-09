package org.example.models;

public class Friendship extends Entity<Integer> {
    private final int userId1;
    private final int userId2;

    public Friendship(int id, int userId1, int userId2) {
        super(id);
        this.userId1 = userId1;
        this.userId2 = userId2;
    }

    public int getUserId1() { return userId1; }
    public int getUserId2() { return userId2; }
}