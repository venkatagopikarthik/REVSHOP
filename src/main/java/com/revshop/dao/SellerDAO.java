package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import org.slf4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SellerDAO {
    private static final Connection connection = DatabaseConfig.getConnection();
    private static final Logger logger = LoggerConfig.getLogger(SellerDAO.class);

    public void registerSeller(int userId, String businessName, String address, String gst) {
        String sql = "INSERT INTO seller_details (user_id, business_name, business_address, gst_number) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, businessName);
            ps.setString(3, address);
            ps.setString(4, gst);
            ps.executeUpdate();
            logger.info("Seller registered successfully");
        } catch (SQLException e) {
            logger.error("Error registering seller", e);
        }
    }

    public int getSellerIdByUserId(int userId) {
        String sql = "SELECT seller_id FROM seller_details WHERE user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("seller_id");
            }
        } catch (SQLException e) {
            logger.error("Error fetching seller id by user id", e);
        }
        return 0;
    }

    public int getUserIdBySellerId(int sellerId) {
        String sql = "SELECT user_id FROM seller_details WHERE seller_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        } catch (SQLException e) {
            logger.error("Error fetching user id by seller id", e);
        }
        return 0;
    }
}
