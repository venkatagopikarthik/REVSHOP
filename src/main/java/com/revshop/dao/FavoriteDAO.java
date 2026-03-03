package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.enums.ProductStatus;
import com.revshop.model.Product;
import org.slf4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDAO {

    private static final Connection connection =
            DatabaseConfig.getConnection();

    private static final Logger logger =
            LoggerConfig.getLogger(FavoriteDAO.class);


    public boolean addFavorite(int userId, int productId) {

        String sql =
                "INSERT INTO favorite(user_id, product_id) VALUES (?, ?)";

        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            logger.error("Error adding to favorite", e);
        }

        return false;
    }


    public boolean removeFavorite(int userId, int productId) {

        String sql =
                "DELETE FROM favorite WHERE user_id = ? AND product_id = ?";

        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            logger.error("Error removing favorite", e);
        }

        return false;
    }


    public List<Product> viewFavorites(int userId) {

        List<Product> products = new ArrayList<>();

        String sql = " SELECT p.* \n" +
                "                FROM favorite f \n" +
                "                JOIN product p \n" +
                "                ON f.product_id = p.product_id \n" +
                "                WHERE f.user_id = ?";



        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                products.add(new Product(
                        rs.getInt("product_id"),
                        rs.getInt("seller_id"),
                        rs.getInt("category_id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("product_price"),
                        rs.getDouble("discount"),
                        rs.getString("description"),
                        ProductStatus.valueOf(rs.getString("status")),
                        rs.getInt("inventory_threshold"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime()
                ));
            }

        } catch (SQLException e) {
            logger.error("Error fetching favorites", e);
        }

        return products;
    }
}