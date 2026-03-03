package com.revshop.controllers;

import com.revshop.service.*;

import java.util.Scanner;

public class UserController {

    private final Scanner scanner = new Scanner(System.in);
    private final UserService userService = new UserService();
    private final ProductService productService = new ProductService();
    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();
    private final PaymentService paymentService = new PaymentService();
    private final ReviewService reviewService = new ReviewService();
    private final FavoriteService favoriteService = new FavoriteService();
    private final NotificationService notificationService = new NotificationService();

    /**
     * USER REGISTER
     */
    public void userRegister() {
        System.out.println("\n===== USER REGISTRATION =====");
         userService.registerUser();

    }

    /**
     * USER LOGIN
     */
    public void userLogin() {
        System.out.println("\n===== USER LOGIN =====");

        userService.loginUser();

        Integer userId = SessionContext.getCurrentUserId();

        if (userId == null || userId <= 0) {
            System.out.println("Login failed.");
            return;
        }

        System.out.println("Login successful. User ID (auto): " + userId);
        showUserMenu();
    }

    /**
     * USER MENU (After Login)
     */
    private void showUserMenu() {

        while (true) {

            Integer userId = SessionContext.getCurrentUserId();
            if (userId == null || userId <= 0) {
                System.out.println("Session expired. Please login again.");
                return;
            }

            System.out.println("\n===== USER MENU =====");
            System.out.println("1. Browse Products");
            System.out.println("2. Search Product");
            System.out.println("3. Add To Cart");
            System.out.println("4. Remove From Cart");
            System.out.println("5. Update Cart Quantity");
            System.out.println("6. View Cart");
            System.out.println("7. Place Order");
            System.out.println("8. Order History");
            System.out.println("9. Make Payment");
            System.out.println("10. Add Review");
            System.out.println("11. View Reviews");
            System.out.println("12. Add Favorite");
            System.out.println("13. Remove Favorite");
            System.out.println("14. View Favorites");
            System.out.println("15. View Notifications");
            System.out.println("16. Change Password");
            System.out.println("0. Logout");

            System.out.print("Enter choice: ");

            int choice;
            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                scanner.nextLine();
                System.out.println("Invalid input.");
                continue;
            }
            scanner.nextLine();

            switch (choice) {

                case 1:
                    productService.getAllProducts();
                    break;

                case 2:
                    System.out.print("Enter keyword: ");
                    String keyword = scanner.nextLine();
                    productService.searchProduct(keyword);
                    break;

                case 3:
                    try {
                        System.out.print("Enter Product ID: ");
                        int pid = scanner.nextInt();
                        System.out.print("Enter Quantity: ");
                        int qty = scanner.nextInt();
                        scanner.nextLine();
                        cartService.addToCart(pid, qty);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 4:
                    try {
                        System.out.print("Enter Product ID: ");
                        int pid = scanner.nextInt();
                        scanner.nextLine();
                        cartService.removeFromCart(pid);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 5:
                    try {
                        System.out.print("Enter Product ID: ");
                        int pid = scanner.nextInt();
                        System.out.print("Enter New Quantity: ");
                        int qty = scanner.nextInt();
                        scanner.nextLine();
                        cartService.updateQuantity(pid, qty);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 6:
                    cartService.viewCart();
                    break;

                case 7:
                    orderService.placeOrder();
                    break;

                case 8:
                    orderService.viewOrderHistory();
                    break;

                case 9:
                    try {
                        System.out.print("Enter Order ID: ");
                        int orderId = scanner.nextInt();
                        scanner.nextLine();
                        paymentService.makePayment(orderId);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 10:
                    try {
                        System.out.print("Enter Product ID: ");
                        int pid = scanner.nextInt();
                        System.out.print("Enter Rating: ");
                        int rating = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Enter Review: ");
                        String review = scanner.nextLine();
                        reviewService.addReview(pid, rating, review);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 11:
                    try {
                        System.out.print("Enter Product ID: ");
                        int pid = scanner.nextInt();
                        scanner.nextLine();
                        reviewService.getProductReviews(pid);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 12:
                    try {
                        System.out.print("Enter Product ID: ");
                        int pid = scanner.nextInt();
                        scanner.nextLine();
                        favoriteService.addFavorite(pid);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 13:
                    try {
                        System.out.print("Enter Product ID: ");
                        int pid = scanner.nextInt();
                        scanner.nextLine();
                        favoriteService.removeFavorite(pid);
                    } catch (Exception e) {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                    }
                    break;

                case 14:
                    favoriteService.viewFavorites();
                    break;

                case 15:
                    notificationService.viewNotifications();
                    break;

                case 16:
                    userService.changePassword();
                    break;

                case 0:
                    SessionContext.clear();
                    System.out.println("Logged out successfully.");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}