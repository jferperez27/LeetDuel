package dev.jferperez.duel_server.responses;

import dev.jferperez.duel_server.model.User;

/**
 * To replace return of User model to prevent sending entire User object fields.
 * @param id
 * @param username
 * @param email
 */
public record UserResponse(Long id, String username, String email) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getDisplayName(), user.getEmail());
    }
}
