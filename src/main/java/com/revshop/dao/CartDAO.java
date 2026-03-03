package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.model.CartItems;
import org.slf4j.Logger;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    private static final Connection connection= DatabaseConfig.getConnection();
    private static Logger logger= LoggerConfig.getLogger(CartDAO.class);
    /**
     * return cart_id for user or -1 if none
     */
    private int getCartIdForUser(int userId) {
        String sql = "SELECT cart_id FROM cart WHERE user_id = ? LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("cart_id");
            }
        } catch (SQLException e) {
            logger.error("Error fetching cart id for user", e);
        }
        return -1;
    }

    public boolean addToCart(int userId,int productId,int quantity){
        int cartId = getCartIdForUser(userId);
        if (cartId <= 0) {
            // create new cart row
            String sqlForCart="INSERT INTO cart (user_id) VALUES (?)";
            try (PreparedStatement ps = connection.prepareStatement(sqlForCart, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        cartId = keys.getInt(1);
                    }
                }
            } catch (SQLException e) {
                logger.error("Error creating new cart for user", e);
                return false;
            }
            if (cartId <= 0) {
                logger.error("Unable to create or retrieve cart id for user " + userId);
                return false;
            }
        }

        String sqlForCartItems="INSERT INTO cart_items(cart_id,product_id,quantity) VALUES(?,?,?)";
        boolean isAdded=false;
        try (PreparedStatement preparedStatementForCartItems=connection.prepareStatement(sqlForCartItems)){
            preparedStatementForCartItems.setInt(1,cartId);
            preparedStatementForCartItems.setInt(2,productId);
            preparedStatementForCartItems.setInt(3,quantity);
            preparedStatementForCartItems.executeUpdate();
            isAdded=true;
        } catch (SQLException e) {
            logger.error("Error adding product to cart",e);
        }
        return isAdded;
    }
    public boolean removeFromCart(int userId, int productId) {

        String sql = "DELETE ci FROM cart_items ci " +
                "JOIN cart c ON ci.cart_id = c.cart_id " +
                "WHERE c.user_id = ? AND ci.product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                logger.info("Product removed from cart successfully");
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error removing product from cart", e);
        }
        return false;
    }
    public boolean updateQuantity(int userId, int productId, int quantity) {

        String sql = "UPDATE cart_items ci JOIN cart c ON ci.cart_id = c.cart_id " +
                "SET ci.quantity = ? WHERE c.user_id = ? AND ci.product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, userId);
            ps.setInt(3, productId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Cart quantity updated successfully");
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error updating cart quantity", e);
        }

        return false;
    }

    public List<CartItems> viewCart() {
        String sql = "SELECT * FROM cart_items";
        List<CartItems> cartItems = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                cartItems.add(new CartItems(
                        resultSet.getInt(1),
                        resultSet.getInt(2),
                        resultSet.getInt(3),
                        resultSet.getInt(4),
                        resultSet.getTimestamp(5).toLocalDateTime()
                ));
            }
            logger.info("Cart Items Fetched Success");
        } catch (SQLException e) {
            logger.error("Error viewing the cart", e);
        }
        return cartItems;
    }

    public List<CartItems> viewCart(int userId) {
        String sql = "SELECT ci.cart_item_id, ci.cart_id, ci.product_id, p.product_name, ci.quantity, ci.added_at " +
                "FROM cart_items ci " +
                "INNER JOIN cart c ON ci.cart_id = c.cart_id " +
                "INNER JOIN product p ON ci.product_id = p.product_id " +
                "WHERE c.user_id = ?";
        List<CartItems> cartItems = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet resultSet = ps.executeQuery();
            while (resultSet.next()) {
                cartItems.add(new CartItems(
                        resultSet.getInt(1),
                        resultSet.getInt(2),
                        resultSet.getInt(3),
                        resultSet.getString(4),
                        resultSet.getInt(5),
                        resultSet.getTimestamp(6).toLocalDateTime()
                ));
            }
            logger.info("Cart items fetched for user");
        } catch (SQLException e) {
            logger.error("Error viewing cart for user", e);
        }
        return cartItems;
    }

    /**
     * Remove everything from the user's cart (used after order placement).
     */
    public void clearCart(int userId) {
        String sql = "DELETE ci FROM cart_items ci JOIN cart c ON ci.cart_id=c.cart_id WHERE c.user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
            logger.info("Cleared cart for user " + userId);
        } catch (SQLException e) {
            logger.error("Error clearing cart for user", e);
        }
        // optional: delete cart row too
        String sql2 = "DELETE FROM cart WHERE user_id = ?";
        try (PreparedStatement ps2 = connection.prepareStatement(sql2)) {
            ps2.setInt(1, userId);
            ps2.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting cart row for user", e);
        }
    }
}
