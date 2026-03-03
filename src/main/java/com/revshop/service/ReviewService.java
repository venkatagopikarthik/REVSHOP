package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.ReviewDAO;
import com.revshop.model.ProductReviews;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ReviewService {

    private static final Logger logger =
            LoggerConfig.getLogger(ReviewService.class);

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final Scanner scanner = new Scanner(System.in);


    public void addReview(int productId, int rating, String description) {

        Integer userId = SessionContext.getCurrentUserId();

        if (userId == null || userId <= 0) {
            logger.error("No logged-in user. Please login first.");
            return;
        }

        if (productId <= 0) {
            logger.error("Invalid product ID");
            return;
        }

        if (rating < 1 || rating > 5) {
            logger.error("Rating must be between 1 and 5");
            return;
        }

        if (description == null || description.trim().isEmpty()) {
            logger.error("Review description cannot be empty");
            return;
        }

        reviewDAO.addReview(productId, userId, rating, description);

        logger.info("Review added successfully");
    }


    public void getProductReviews(int productId) {

        if (productId <= 0) {
            logger.error("Invalid product ID");
            return;
        }

        Optional<List<ProductReviews>> optionalReviews =
                reviewDAO.getProductReviews(productId);

        if (optionalReviews==null ||
                optionalReviews.get().isEmpty()) {

            logger.warn("No reviews found for this product");
            return;
        }

        printReviewTable(optionalReviews.get());
    }

    private void printReviewTable(List<ProductReviews> reviews) {

        System.out.println(
                "-------------------------------------------------------------------");
        System.out.printf(
                "%-5s %-8s %-8s %-30s %-20s%n",
                "ID", "USER", "RATING", "DESCRIPTION", "CREATED_AT");
        System.out.println(
                "-------------------------------------------------------------------");

        for (ProductReviews review : reviews) {

            System.out.printf(
                    "%-5d %-8d %-8d %-30s %-20s%n",
                    review.getReviewId(),
                    review.getUserId(),
                    review.getRating(),
                    review.getRatingDescription(),
                    review.getCreatedAt()
            );
        }

        System.out.println(
                "-------------------------------------------------------------------");
    }
}