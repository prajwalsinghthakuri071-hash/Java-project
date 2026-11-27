package com.fooddonation.service;

import com.fooddonation.dao.UserDAO;
import com.fooddonation.exception.*;
import com.fooddonation.factory.DAOFactory;
import com.fooddonation.model.*;
import com.fooddonation.util.PasswordUtil;
import com.fooddonation.util.ValidationUtil;

import java.util.List;

/**
 * Service class for user operations.
 */
public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = DAOFactory.getUserDAO();
    }

    /**
     * Register a new user.
     */
    public User registerUser(String username, String password, String email, String phone,
                             String fullName, String address, String role, String organizationName)
            throws FoodDonationException {

        // Validate input
        if (!ValidationUtil.isValidUsername(username)) {
            throw new FoodDonationException("Invalid username. Use 3-50 alphanumeric characters.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new FoodDonationException("Password must be at least 6 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new FoodDonationException("Invalid email format.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new FoodDonationException("Invalid phone number. Use 10 digits.");
        }

        // Check if username already exists
        if (userDAO.usernameExists(username)) {
            throw new DuplicateUserException(username);
        }

        // Create user based on role
        UserRole userRole = UserRole.fromString(role);
        User user;

        switch (userRole) {
            case DONOR:
                user = new Donor(username, PasswordUtil.hashPassword(password), email, fullName);
                break;
            case RECIPIENT:
                user = new Recipient(username, PasswordUtil.hashPassword(password), email, fullName);
                break;
            default:
                user = new Donor(username, PasswordUtil.hashPassword(password), email, fullName);
        }

        user.setPhone(phone);
        user.setAddress(address);
        user.setOrganizationName(organizationName);

        userDAO.insert(user);
        return user;
    }

    /**
     * Authenticate user login.
     */
    public User login(String username, String password)
            throws AuthenticationException, FoodDonationException {

        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Username is required");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new AuthenticationException("Password is required");
        }

        return userDAO.authenticate(username.trim(), PasswordUtil.hashPassword(password.trim()));
    }

    /**
     * Get user by ID.
     */
    public User getUserById(int id) throws FoodDonationException {
        User user = userDAO.findById(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return user;
    }

    /**
     * Get all users.
     */
    public List<User> getAllUsers() throws FoodDonationException {
        return userDAO.findAll();
    }

    /**
     * Get users by role.
     */
    public List<User> getUsersByRole(UserRole role) throws FoodDonationException {
        return userDAO.findByRole(role);
    }

    /**
     * Toggle user active status.
     */
    public void toggleUserStatus(int userId) throws FoodDonationException {
        User user = getUserById(userId);
        user.setActive(!user.isActive());
        userDAO.update(user);
    }

    /**
     * Count users by role.
     */
    public int countUsersByRole(UserRole role) throws FoodDonationException {
        return userDAO.countByRole(role);
    }
}
