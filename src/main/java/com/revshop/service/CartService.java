package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.CartDAO;
import com.revshop.model.CartItems;
import org.slf4j.Logger;

import java.util.List;
import java.util.Scanner;

public class CartService {

    private static final Logger logger =
            LoggerConfig.getLogger(CartService.class);

    private final CartDAO cartDAO = new CartDAO();
    private final Scanner scanner = new Scanner(System.in);


    public void addToCart(int productId, int quantity) {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        if (productId <= 0) {
            logger.error("Invalid Product ID");
            return;
        }

        // verify product exists to avoid FK error
        if (!new com.revshop.dao.ProductDAO().existsById(productId)) {
            logger.error("Product with ID {} does not exist", productId);
            System.out.println("That product ID is not valid. Please choose a valid product.");
            return;
        }

        if (quantity <= 0) {
            logger.error("Quantity must be greater than 0");
            return;
        }

        boolean added =
                cartDAO.addToCart(userId, productId, quantity);

        if (added) {
            logger.info("Product added to cart successfully");
        } else {
            logger.error("Failed to add product to cart");
        }
    }

    public void removeFromCart(int productId) {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        if (productId <= 0) {
            logger.error("Invalid Product ID");
            return;
        }

        boolean removed =
                cartDAO.removeFromCart(userId, productId);

        if (removed) {
            logger.info("Product removed from cart");
        } else {
            logger.warn("Product not found in cart");
        }
    }

    public void updateQuantity(int productId,
                               int quantity) {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        if (productId <= 0) {
            logger.error("Invalid IDs");
            return;
        }

        if (quantity <= 0) {
            logger.error("Quantity must be greater than 0");
            return;
        }

        boolean updated =
                cartDAO.updateQuantity(userId,
                        productId, quantity);

        if (updated) {
            logger.info("Cart quantity updated successfully");
        } else {
            logger.warn("Cart update failed");
        }
    }


    public void viewCart() {
        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            System.out.println("Please login first to view cart.");
            return;
        }
        List<CartItems> cartItems = cartDAO.viewCart(userId);
        if (cartItems == null || cartItems.isEmpty()) {
            logger.warn("Cart is empty");
            System.out.println("Your cart is empty.");
            return;
        }
        printCartTable(cartItems);
    }


    private void printCartTable(List<CartItems> cartItems) {

        System.out.println(
                "--------------------------------------------------------------------");
        System.out.printf("%-10s %-20s %-12s %-10s %-15s%n",
                "CART_ID", "PRODUCT_NAME", "PRODUCT_ID",
                "QUANTITY", "ADDED_AT");
        System.out.println(
                "--------------------------------------------------------------------");

        for (CartItems item : cartItems) {

            System.out.printf("%-10d %-20s %-12d %-10d %-15s%n",
                    item.getCartId(),
                    item.getProductName(),
                    item.getProductId(),
                    item.getQuantity(),
                    item.getAddedAt());
        }

        System.out.println(
                "------------------------------------------------------------");
    }
}