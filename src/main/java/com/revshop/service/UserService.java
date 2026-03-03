package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.UserDAO;
import com.revshop.enums.Role;
import com.revshop.model.User;
import org.slf4j.Logger;

import java.util.Scanner;

public class UserService {

    private static final Logger logger =
            LoggerConfig.getLogger(UserService.class);

    private final UserDAO userDAO = new UserDAO();
    private final Scanner scanner = new Scanner(System.in);

    public void registerUser() {

        System.out.println("===== Register User =====");

        System.out.print("Name: ");
        String name = scanner.nextLine();

        if (!isValidName(name)) {
            logger.error("Name cannot be empty");
            return;
        }

        System.out.print("Email: ");
        String email = scanner.nextLine();

        if (!isValidEmail(email)) {
            logger.error("Invalid email format");
            return;
        }

        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (!isValidPassword(password)) {
            logger.error("Password must be at least 8 characters and contain a digit");
            return;
        }

        System.out.print("Phone: ");
        long phone = scanner.nextLong();
        scanner.nextLine();

        if (!isValidPhone(phone)) {
            logger.error("Phone number must be 10 digits");
            return;
        }

        User user = new User(name, email, password,
                Role.BUYER, phone);

        boolean created = userDAO.registerUser(user);
        if (!created) {
            logger.error("Unable to save user data to database");
            System.out.println("Registration failed. Please try again later.");
            return;
        }

        int userId = userDAO.getUserIdByEmail(email);
        if (userId > 0) {
            SessionContext.setCurrentUserId(userId);
        }

        logger.info("User registered successfully");
    }


    public int registerSellerUser() {
        System.out.println("===== Admin (Seller) Registration - User =====");
        System.out.print("Name: ");
        String name = scanner.nextLine();
        if (!isValidName(name)) {
            logger.error("Name cannot be empty");
            return 0;
        }
        System.out.print("Email: ");
        String email = scanner.nextLine();
        if (!isValidEmail(email)) {
            logger.error("Invalid email format");
            return 0;
        }
        System.out.print("Password: ");
        String password = scanner.nextLine();
        if (!isValidPassword(password)) {
            logger.error("Password must be at least 8 characters and contain a digit");
            return 0;
        }
        System.out.print("Phone: ");
        long phone = scanner.nextLong();
        scanner.nextLine();
        if (!isValidPhone(phone)) {
            logger.error("Phone number must be 10 digits");
            return 0;
        }
        User user = new User(name, email, password, Role.SELLER, phone);
        boolean created = userDAO.registerUser(user);
        if (!created) {
            logger.error("Unable to save seller user data to database");
            System.out.println("Seller registration failed. Please try again later.");
            return 0;
        }
        int userId = userDAO.getUserIdByEmail(email);
        if (userId > 0) {
            SessionContext.setCurrentUserId(userId);
        }
        logger.info("Seller user registered successfully");
        return userId;
    }

    public void loginUser() {

        System.out.println("===== Login =====");

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (!isValidEmail(email) || password == null || password.isEmpty()) {
            logger.error("Invalid credentials input");
            return;
        }

        boolean success = userDAO.loginUser(email, password);

        if (success) {
            int userId = userDAO.getUserIdByEmail(email);
            if (userId > 0) {
                SessionContext.setCurrentUserId(userId);
            }
            logger.info("Login successful");
            System.out.println("Login successful!");
        } else {
            logger.warn("Invalid email or password");
            System.out.println("Invalid email or password");
        }
    }

    public void changePassword() {

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Old Password: ");
        String oldPass = scanner.nextLine();

        System.out.print("New Password: ");
        String newPass = scanner.nextLine();

        if (oldPass.equals(newPass)) {
            logger.warn("Old and new password cannot be same");
            return;
        }

        if (!isValidPassword(newPass)) {
            logger.error("New password not strong enough");
            return;
        }

        boolean changed =
                userDAO.changePassword(email, oldPass, newPass);

        if (changed) {
            logger.info("Password changed successfully");
            System.out.println("Password changed successfully");
        } else {
            logger.warn("Failed to change password. Check email/password");
            System.out.println("Failed to change password");
        }
    }


    private boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    private boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$");
    }

    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) return false;
        return password.chars().anyMatch(Character::isDigit);
    }

    private boolean isValidPhone(long phone) {
        return String.valueOf(phone).matches("\\d{10}");
    }
}