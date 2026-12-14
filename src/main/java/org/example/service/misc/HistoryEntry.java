package org.example.service.misc;

import org.example.models.RequestStatus;

import java.time.LocalDateTime;

/**
 * One line of a user's history report.
 *
 * @param date      when it happened (friendship creation or request date)
 * @param type      friendship, request sent or request received
 * @param otherUser the name of the other user involved
 * @param status    the request status, or {@code null} for a friendship
 */
public record HistoryEntry(LocalDateTime date, HistoryType type,
                           String otherUser, RequestStatus status) {
}
