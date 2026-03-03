package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.OrderDAO;
import com.revshop.enums.OrderStatus;
import com.revshop.model.OrderItem;
import com.revshop.model.Orders;
import com.revshop.model.CartItems;
import com.revshop.dao.CartDAO;
import com.revshop.model.Product;
import com.revshop.dao.ProductDAO;
import com.revshop.dao.SellerDAO;
import com.revshop.enums.NotificationType;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class OrderService {

    private static final Logger logger =
            LoggerConfig.getLogger(OrderService.class);

    private final OrderDAO orderDAO = new OrderDAO();
    private final Scanner scanner = new Scanner(System.in);

    public void placeOrder() {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        // show cart to user for review
        new CartService().viewCart();

        List<CartItems> cartItems = new CartDAO().viewCart(userId);
        if (cartItems == null || cartItems.isEmpty()) {
            logger.warn("Cart is empty; cannot place order");
            System.out.println("Your cart is empty.");
            return;
        }

        System.out.print("Enter Shipping Address: ");
        String shippingAddress = scanner.nextLine();
        System.out.print("Enter Billing Address: ");
        String billingAddress = scanner.nextLine();
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            logger.error("Shipping address cannot be empty");
            return;
        }
        if (billingAddress == null || billingAddress.trim().isEmpty()) {
            logger.error("Billing address cannot be empty");
            return;
        }

        List<OrderItem> items = new ArrayList<>();
        double totalAmount = 0;

        // convert each cart item to order item
        com.revshop.dao.ProductDAO prodDao = new com.revshop.dao.ProductDAO();
        for (CartItems ci : cartItems) {
            int productId = ci.getProductId();
            Optional<Product> opt = prodDao.getProductById(productId);
            if (!opt.isPresent()) {
                logger.error("Product {} disappeared while placing order", productId);
                continue;
            }
            com.revshop.model.Product p = opt.get();
            int sellerId = p.getSellerId();
            int qty = ci.getQuantity();
            double price = p.getProductPrice();
            double subtotal = qty * price;
            totalAmount += subtotal;
            items.add(new OrderItem(productId, sellerId, qty, price, subtotal));
        }

        Orders order = new Orders();
        order.setUserId(userId);
        order.setShippingAddress(shippingAddress);
        order.setBillingAddress(billingAddress);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PLACED);

        int orderId = orderDAO.placeOrder(order, items);

        if (orderId > 0) {

            new CartDAO().clearCart(userId);
            logger.info("Order placed successfully. Order ID: {}", orderId);


            ProductDAO prodDao2 = new ProductDAO();
            SellerDAO sellerDao = new SellerDAO();
            NotificationService notifSvc = new NotificationService();
            for (OrderItem oi : items) {
                int prodId = oi.getProductId();
                prodDao2.getProductById(prodId).ifPresent(p -> {
                    int oldQty = p.getQuantity();
                    int newQty = oldQty - oi.getQuantity();
                    if (newQty < 0) newQty = 0;
                    prodDao2.updateStock(prodId, newQty);
                    logger.info("Reduced stock for product {}: {} -> {}", prodId, oldQty, newQty);
                    if (newQty <= p.getInventoryThreshold()) {
                        int sellerUserId = sellerDao.getUserIdBySellerId(p.getSellerId());
                        String message = String.format("Product '%s' low on stock: %d remaining",
                                p.getProductName(), newQty);
                        notifSvc.addNotification(sellerUserId, message, NotificationType.STOCK);
                    }
                });
            }
        } else {
            logger.error("Order placement failed");
        }
    }


    public void viewOrderHistory() {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        List<Orders> orders =
                orderDAO.viewOrderHistory(userId);

        if (orders == null || orders.isEmpty()) {
            logger.warn("No orders found");
            return;
        }

        printOrderTable(orders);
    }


    public void viewSellerOrders(int sellerId) {

        if (sellerId <= 0) {
            logger.error("Invalid seller id");
            return;
        }

        List<com.revshop.model.SellerOrder> items =
                orderDAO.getOrdersBySellerId(sellerId);

        if (items == null || items.isEmpty()) {
            logger.warn("No orders found for seller");
            return;
        }

        printSellerOrderTable(items);
    }

    // ================================
    // Order Table
    // ================================
    private void printOrderTable(List<Orders> orders) {

        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("%-8s %-20s %-12s %-15s%n",
                "ID", "ORDERED_AT", "TOTAL", "STATUS");
        System.out.println("--------------------------------------------------------------------------");

        for (Orders o : orders) {

            System.out.printf("%-8d %-20s %-12.2f %-15s%n",
                    o.getOrderId(),
                    o.getOrders_at(),
                    o.getTotalAmount(),
                    o.getStatus().name());
        }

        System.out.println("--------------------------------------------------------------------------");
    }

    // ================================
    // Seller Order Table
    // ================================
    private void printSellerOrderTable(List<com.revshop.model.SellerOrder> items) {

        System.out.println("----------------------------------------------------------------------");
        System.out.printf("%-8s %-10s %-6s %-8s %-8s %-15s %-10s %-20s%n",
                "ORDER", "PRODUCT", "QTY", "PRICE", "SUBTTL", "USER_ID", "USERNAME", "EMAIL");
        System.out.println("----------------------------------------------------------------------");
        for (com.revshop.model.SellerOrder o : items) {
            System.out.printf("%-8d %-10d %-6d %-8.2f %-8.2f %-15d %-10s %-20s%n",
                    o.getOrderId(),
                    o.getProductId(),
                    o.getQuantity(),
                    o.getPriceAtPurchase(),
                    o.getSubtotal(),
                    o.getUserId(),
                    o.getUserName(),
                    o.getUserEmail());
        }
        System.out.println("----------------------------------------------------------------------");
    }
}