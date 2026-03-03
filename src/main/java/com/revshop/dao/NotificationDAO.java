package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.enums.NotificationType;
import com.revshop.model.Notification;
import org.slf4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    private static final Connection connection= DatabaseConfig.getConnection();
    private static Logger logger= LoggerConfig.getLogger(CartDAO.class);
    public void addNotification(
                                int userId,
                                String message,
                                String type)  {

        String sql = "INSERT INTO notification(user_id, message, type) VALUES (?, ?, ?) ";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.setString(3, type);
            ps.executeUpdate();
            logger.info("Notification added Success");
        }catch (SQLException e){
            logger.error("Error adding notification"+e);
        }
    }
    public List<Notification> viewNotifications(int userId)  {

        List<Notification> list = new ArrayList<>();

        String sql = "SELECT * FROM notification WHERE user_id = ?";

        try (
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Notification(
                        rs.getInt("notification_id"),
                        rs.getInt("user_id"),
                        rs.getString("message"),
                        NotificationType.valueOf(rs.getString("type")),
                        rs.getBoolean("is_read"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
            logger.info("Notifications fetched successfull..");
        }catch (SQLException e){
            logger.error("Error fetching notification"+e);
        }

        return list;
    }
    public void markAsRead(
                           int notificationId)  {

        String sql = "UPDATE notification SET is_read = TRUE WHERE notification_id = ?";


        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.executeUpdate();
            logger.info("Updated notification status to read success");
        }catch (SQLException e){
            logger.error("Error Updated notification status to read\""+e);
        }
    }
}
