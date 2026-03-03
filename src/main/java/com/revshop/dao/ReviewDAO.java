package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.model.ProductReviews;
import org.slf4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReviewDAO {
    private static final Connection connection= DatabaseConfig.getConnection();
    private static Logger logger= LoggerConfig.getLogger(ReviewDAO.class);
    public void addReview(
                          int productId,
                          int userId,
                          int rating,
                          String description) {

        String sql = "INSERT INTO product_reviews (product_id, user_id, rating, rating_desc) VALUES (?, ?, ?, ?) ";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, userId);
            ps.setInt(3, rating);
            ps.setString(4, description);
            ps.executeUpdate();
            logger.info("Review added successfully!!!!!");
        }catch (SQLException e){
            logger.info("Error creating review");
        }
    }
    public Optional<List<ProductReviews>> getProductReviews(int productId) {

        List<ProductReviews> reviews = new ArrayList<>();

        String sql = "SELECT * FROM product_reviews WHERE product_id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                reviews.add(new ProductReviews(
                        rs.getInt("review_id"),
                        rs.getInt("product_id"),
                        rs.getInt("user_id"),
                        rs.getInt("rating"),
                        rs.getString("rating_desc"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
            logger.info("Reviews Fetched successfully....");
        }catch (SQLException e){
            logger.info("Error fetching reviews");
        }

        return Optional.ofNullable(reviews);
    }
}
