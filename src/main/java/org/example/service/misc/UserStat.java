package org.example.service.misc;


import org.example.models.User;

/**
 * A user together with the number of friends they have.
 *
 * @param user        the user
 * @param friendCount how many friends the user has
 */
public record UserStat(User user, long friendCount) {
}
