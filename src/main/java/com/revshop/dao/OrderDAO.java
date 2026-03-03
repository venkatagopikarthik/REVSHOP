package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.enums.OrderStatus;
import com.revshop.model.OrderItem;
import com.revshop.model.Orders;
import org.slf4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    private static final Connection connection= DatabaseConfig.getConnection();
    private static final Logger logger = LoggerConfig.getLogger(OrderDAO.class);
    public int placeOrder(
                          Orders order,
                          List<OrderItem> items) {


        String orderSql = "INSERT INTO orders (user_id, total_amount, shipping_address, billing_address, status) VALUES (?, ?, ?, ?, ?)";
        int orderId = 0;

        try (PreparedStatement orderStmt = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
            orderStmt.setInt(1, order.getUserId());
            orderStmt.setDouble(2, order.getTotalAmount());
            orderStmt.setString(3, order.getShippingAddress());
            orderStmt.setString(4, order.getBillingAddress());
            orderStmt.setString(5, order.getStatus().toString());
            orderStmt.executeUpdate();

            ResultSet rs = orderStmt.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getInt(1);
            } else {
                logger.error("Failed to get generated order ID");
            }
            logger.info("Order added success");
        } catch (SQLException e) {
            logger.error("Error adding orders", e);
        }


        String itemSql = "INSERT INTO order_items (order_id, product_id, seller_id, quantity, price_at_purchase, subtotal) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement itemStmt =
                     connection.prepareStatement(itemSql)) {

            for (OrderItem item : items) {

                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, item.getProductId());
                itemStmt.setInt(3, item.getSellerId());
                itemStmt.setInt(4, item.getQuantity());
                itemStmt.setDouble(5, item.getPriceAtPurchase());
                itemStmt.setDouble(6, item.getSubtotal());

                itemStmt.addBatch();
            }

            itemStmt.executeBatch();
            logger.info("Orders added success..");
        }catch (SQLException e){
            logger.error("Error adding orders items");
        }

        return orderId;
    }
    public List<Orders> viewOrderHistory(int userId)  {

        List<Orders> orders = new ArrayList<>();

        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY ordered_at DESC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Orders order = new Orders(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("ordered_at").toLocalDateTime(),
                        rs.getDouble("total_amount"),
                        rs.getString("shipping_address"),
                        rs.getString("billing_address"),
                       OrderStatus.valueOf( rs.getString("status"))
                );

                orders.add(order);
            }
            logger.info("order history fetched success..");

        }catch (SQLException e){
            logger.error("Error fetching history..");
        }

        return orders;
    }
    //seller side
    public List<com.revshop.model.SellerOrder> getOrdersBySellerId(int sellerId)  {

        List<com.revshop.model.SellerOrder> list = new ArrayList<>();

        // join orders and users to obtain purchaser info
        String sql = "SELECT oi.order_id, oi.product_id, oi.seller_id, oi.quantity, " +
                "oi.price_at_purchase, oi.subtotal, o.user_id, u.user_name, u.email " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "JOIN `users` u ON o.user_id = u.user_id " +
                "WHERE oi.seller_id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, sellerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new com.revshop.model.SellerOrder(
                        rs.getInt("order_id"),
                        rs.getInt("product_id"),
                        rs.getInt("seller_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("price_at_purchase"),
                        rs.getDouble("subtotal"),
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getString("email")
                ));
            }
        }catch (SQLException e){
            logger.error("Error fetching seller orders", e);
        }

        return list;
    }

    // helper used by payment logic
    public List<OrderItem> getItemsByOrderId(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new OrderItem(
                        rs.getInt("order_id"),
                        rs.getInt("product_id"),
                        rs.getInt("seller_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("price_at_purchase"),
                        rs.getDouble("subtotal")
                ));
            }
        } catch (SQLException e) {
            logger.error("Error fetching order items by order id", e);
        }
        return items;
    }
}
