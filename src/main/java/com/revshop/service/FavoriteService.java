package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.FavoriteDAO;
import com.revshop.model.Product;
import org.slf4j.Logger;

import java.util.List;

public class FavoriteService {

    private static final Logger logger =
            LoggerConfig.getLogger(FavoriteService.class);

    private final FavoriteDAO favoriteDAO =
            new FavoriteDAO();


    public void addFavorite(int productId) {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        if (productId <= 0) {
            logger.error("Invalid input values");
            return;
        }

        boolean added =
                favoriteDAO.addFavorite(userId, productId);

        if (added) {
            logger.info("Product added to favorites");
        } else {
            logger.warn("Unable to add product to favorites");
        }
    }

    public void removeFavorite(int productId) {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        if (productId <= 0) {
            logger.error("Invalid input values");
            return;
        }

        boolean removed =
                favoriteDAO.removeFavorite(userId, productId);

        if (removed) {
            logger.info("Product removed from favorites");
        } else {
            logger.warn("Product not found in favorites");
        }
    }


    public void viewFavorites() {

        Integer userId = SessionContext.getCurrentUserId();
        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        List<Product> products =
                favoriteDAO.viewFavorites(userId);

        if (products == null || products.isEmpty()) {
            logger.warn("No favorite products found");
            return;
        }

        printFavoriteTable(products);
    }


    private void printFavoriteTable(List<Product> products) {

        System.out.println(
                "---------------------------------------------------------------");
        System.out.printf("%-5s %-20s %-10s %-8s%n",
                "ID", "NAME", "PRICE", "QTY");
        System.out.println(
                "---------------------------------------------------------------");

        for (Product product : products) {

            System.out.printf("%-5d %-20s %-10.2f %-8d%n",
                    product.getProductId(),
                    product.getProductName(),
                    product.getProductPrice(),
                    product.getQuantity());
        }

        System.out.println(
                "---------------------------------------------------------------");
    }
}