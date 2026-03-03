package com.revshop;

import com.revshop.controllers.SellerController;
import com.revshop.controllers.UserController;

import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        UserController userController = new UserController();
        SellerController sellerController = new SellerController();

        boolean running = true;
        while (running) {
            System.out.println("\n===== REVSHOP - MAIN MENU =====");
            System.out.println("1. User Register");
            System.out.println("2. User Login");
            System.out.println("3. Admin Register");
            System.out.println("4. Admin Login");
            System.out.println("0. Exit");

            System.out.print("Enter choice: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    userController.userRegister();
                    break;
                case 2:
                    userController.userLogin();
                    break;
                case 3:
                    sellerController.adminRegister();
                    break;
                case 4:
                    sellerController.adminLogin();
                    break;
                case 0:
                    System.out.println("Exiting RevShop. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }
}
