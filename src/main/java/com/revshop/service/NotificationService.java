package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.NotificationDAO;
import com.revshop.enums.NotificationType;
import com.revshop.model.Notification;
import org.slf4j.Logger;

import java.util.List;

public class NotificationService {

    private static final Logger logger =
            LoggerConfig.getLogger(NotificationService.class);

    private final NotificationDAO notificationDAO =
            new NotificationDAO();

    public void addNotification(int userId,
                                String message,
                                NotificationType type) {

        if (userId <= 0) {
            logger.error("Invalid user id");
            return;
        }

        if (message == null || message.trim().isEmpty()) {
            logger.error("Notification message cannot be empty");
            return;
        }

        if (type == null) {
            logger.error("Notification type cannot be null");
            return;
        }

        notificationDAO.addNotification(
                userId,
                message,
                type.name()
        );

        logger.info("Notification added successfully");
    }

    public void viewNotifications() {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        List<Notification> notifications =
                notificationDAO.viewNotifications(userId);

        if (notifications == null || notifications.isEmpty()) {
            logger.warn("No notifications found");
            return;
        }

        printNotificationTable(notifications);
    }

    public void markAsRead(int notificationId) {

        if (notificationId <= 0) {
            logger.error("Invalid notification id");
            return;
        }

        notificationDAO.markAsRead(notificationId);
        logger.info("Notification marked as read");
    }

    private void printNotificationTable(List<Notification> list) {

        System.out.println("-----------------------------------------------------------------------");
        System.out.printf("%-5s %-25s %-10s %-8s %-20s%n",
                "ID", "MESSAGE", "TYPE", "READ", "CREATED_AT");
        System.out.println("-----------------------------------------------------------------------");

        for (Notification n : list) {

            System.out.printf("%-5d %-25s %-10s %-8s %-20s%n",
                    n.getNotificationId(),
                    n.getMessage(),
                    n.getType().name(),
                    n.isRead(),
                    n.getCreatedAt());
        }

        System.out.println("-----------------------------------------------------------------------");
    }
}