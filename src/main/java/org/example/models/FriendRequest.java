package org.example.models;

import java.time.LocalDateTime;

public class FriendRequest extends Entity<Long> {
    private final int from;
    private final int to;
    private final RequestStatus status;
    private final LocalDateTime date;

    public FriendRequest(Long id, int from, int to, RequestStatus status, LocalDateTime date) {
        super(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    public int getFrom() { return from; }
    public int getTo() { return to; }
    public RequestStatus getStatus() { return status; }
    public LocalDateTime getDate() { return date; }

    /** A copy with a new status; the request itself never changes. */
    public FriendRequest withStatus(RequestStatus newStatus) {
        return new FriendRequest(getId(), from, to, newStatus, date);
    }
}