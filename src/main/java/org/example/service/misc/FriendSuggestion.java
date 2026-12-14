package org.example.service.misc;

import org.example.models.User;

/**
 * A suggested new friend.
 *
 * @param user          the suggested user
 * @param commonFriends how many friends the suggested user has in common with the current user
 */
public record FriendSuggestion(User user, long commonFriends) {
}
