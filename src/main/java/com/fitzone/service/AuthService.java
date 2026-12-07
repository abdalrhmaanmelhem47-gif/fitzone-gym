package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.Role;
import com.fitzone.model.User;
import com.fitzone.repository.UserRepository;

/** Requirements R2 (staff login with lock-out) and R3 (change password). */
public class AuthService {

    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 20;

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public User createUser(String username, String password, Role role) {
        return users.save(username, PasswordHasher.hash(password), role);
    }

    /** R2: Log in a staff user; the account is locked after 3 consecutive failures. */
    public User login(String username, String password) {
        User user = users.findByUsername(username)
                .orElseThrow(() -> new BusinessRuleException("Invalid username or password"));
        if (user.locked()) {
            throw new BusinessRuleException("Account is locked. Contact the administrator");
        }
        if (!PasswordHasher.matches(password, user.passwordHash())) {
            int attempts = user.failedAttempts() + 1;
            boolean lock = attempts >= MAX_FAILED_ATTEMPTS;
            users.updateLoginState(user.id(), attempts, lock);
            if (lock) {
                throw new BusinessRuleException("Account locked after 3 failed attempts");
            }
            throw new BusinessRuleException("Invalid username or password. Attempts left: "
                    + (MAX_FAILED_ATTEMPTS - attempts));
        }
        users.updateLoginState(user.id(), 0, false);
        return new User(user.id(), user.username(), user.passwordHash(), user.role(), 0, false);
    }

    /** R3: Change the password of a staff user. */
    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (!PasswordHasher.matches(currentPassword, user.passwordHash())) {
            throw new BusinessRuleException("Current password is incorrect");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH
                || newPassword.length() > MAX_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be 8-20 characters");
        }
        if (!newPassword.matches(".*[A-Z].*")) {
            throw new ValidationException("Password must contain an uppercase letter");
        }
        if (!newPassword.matches(".*\\d.*")) {
            throw new ValidationException("Password must contain a digit");
        }
        if (newPassword.equals(currentPassword)) {
            throw new BusinessRuleException("New password must differ from the current password");
        }
        users.updatePassword(user.id(), PasswordHasher.hash(newPassword));
    }
}
