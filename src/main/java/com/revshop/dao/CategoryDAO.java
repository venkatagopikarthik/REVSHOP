package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.model.Category;
import org.slf4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    private static final Connection connection = DatabaseConfig.getConnection();
    private static final Logger logger = LoggerConfig.getLogger(CategoryDAO.class);


    public List<Category> getAllCategories() {
        String sql = "SELECT category_id, category_name, description FROM category";
        List<Category> list = new ArrayList<>();
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("description")
                ));
            }
            logger.info("Fetched all categories");
        } catch (SQLException e) {
            logger.error("Error fetching categories", e);
        }
        return list;
    }


    public int getCategoryIdByName(String categoryName) {
        String sql = "SELECT category_id FROM category WHERE category_name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, categoryName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("category_id");
            }
        } catch (SQLException e) {
            logger.error("Error fetching category id by name", e);
        }
        return -1;
    }


    public String getCategoryNameById(int categoryId) {
        String sql = "SELECT category_name FROM category WHERE category_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("category_name");
            }
        } catch (SQLException e) {
            logger.error("Error fetching category name by id", e);
        }
        return null;
    }

    public int createCategory(String categoryName, String description) {
        String sql = "INSERT INTO category (category_name, description) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoryName);
            ps.setString(2, description);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                logger.error("Failed to insert new category");
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error creating category", e);
        }
        return -1;
    }


    public int getOrCreateCategory(String categoryName, String description) {
        int existing = getCategoryIdByName(categoryName);
        if (existing > 0) {
            // optionally update description if provided and different
            if (description != null && !description.trim().isEmpty()) {
                String upd = "UPDATE category SET description = ? WHERE category_id = ?";
                try (PreparedStatement ps = connection.prepareStatement(upd)) {
                    ps.setString(1, description);
                    ps.setInt(2, existing);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    logger.error("Error updating category description", e);
                }
            }
            return existing;
        }
        return createCategory(categoryName, description);
    }
}
