package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.OrderDAO;
import com.revshop.dao.ProductDAO;
import com.revshop.dao.SellerDAO;
import com.revshop.dao.CategoryDAO;
import com.revshop.enums.ProductStatus;
import com.revshop.model.Product;
import org.slf4j.Logger;

import java.util.List;
import java.util.Scanner;

public class SellerService {

    private static final Logger logger =
            LoggerConfig.getLogger(SellerService.class);

    private final SellerDAO sellerDAO = new SellerDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final Scanner scanner = new Scanner(System.in);


    public void registerSeller(int userId) {

        System.out.println("===== Seller Registration =====");

        System.out.print("Business Name: ");
        String businessName = scanner.nextLine();

        System.out.print("Business Address: ");
        String address = scanner.nextLine();

        System.out.print("GST Number: ");
        String gst = scanner.nextLine();

        if (businessName == null || businessName.trim().isEmpty()) {
            logger.error("Business name cannot be empty");
            return;
        }

        if (gst == null || gst.trim().isEmpty()) {
            logger.error("GST number cannot be empty");
            return;
        }


                sellerDAO.registerSeller(userId, businessName, address, gst);


    }


    public void addProduct(int sellerId) {

        System.out.println("===== Add Product =====");

        System.out.print("Product Name: ");
        String name = scanner.nextLine();

        // ask for category details every time and insert into database
        System.out.print("Enter Category Name: ");
        String categoryName = scanner.nextLine();
        System.out.print("Enter Category Description: ");
        String categoryDesc = scanner.nextLine();
        int categoryId = categoryDAO.getOrCreateCategory(categoryName, categoryDesc);
        if (categoryId <= 0) {
            logger.error("Failed to create or locate category");
            return;
        }
        System.out.println("Using category ID " + categoryId);

        System.out.print("Price: ");
        double price = scanner.nextDouble();

        System.out.print("Quantity: ");
        int quantity = scanner.nextInt();

        System.out.print("Discount: ");
        double discount = scanner.nextDouble();

        System.out.print("Inventory Threshold: ");
        int threshold = scanner.nextInt();

        scanner.nextLine();

        System.out.print("Description: ");
        String description = scanner.nextLine();

        if (name == null || name.trim().isEmpty()) {
            logger.error("Product name cannot be empty");
            return;
        }

        if (price <= 0) {
            logger.error("Price must be greater than 0");
            return;
        }

        if (quantity < 0) {
            logger.error("Quantity cannot be negative");
            return;
        }

        Product product = new Product();
        product.setSellerId(sellerId);
        product.setCategoryId(categoryId);
        com.revshop.model.Category cat = new com.revshop.model.Category();
        cat.setCategoryId(categoryId);
        cat.setCategoryName(categoryName);
        cat.setDescription(categoryDesc);
        product.setCategory(cat);
        product.setProductName(name);
        product.setProductPrice(price);
        product.setQuantity(quantity);
        product.setDiscount(discount);
        product.setInventoryThreshold(threshold);
        product.setDescription(description);
        product.setStatus(ProductStatus.AVAILABLE);

         productDAO.addProduct(product);


    }

    public void updateProduct(int sellerId) {

        System.out.println("===== Update Product =====");

        // ask for the product name and resolve its ID
        System.out.print("Enter Product Name: ");
        String lookupName = scanner.nextLine();
        int productId = productDAO.getProductIdByName(lookupName);
        if (productId <= 0) {
            logger.error("No product found with name '" + lookupName + "'");
            return;
        }

        // list categories for reference
        List<com.revshop.model.Category> categories = categoryDAO.getAllCategories();
        if (!categories.isEmpty()) {
            System.out.println("Available categories:");
            for (com.revshop.model.Category c : categories) {
                System.out.printf("  %d - %s%n", c.getCategoryId(), c.getCategoryName());
            }
        }
        System.out.print("Enter Category Name: ");
        String categoryName = scanner.nextLine();
        int categoryId = categoryDAO.getCategoryIdByName(categoryName);
        if (categoryId <= 0) {
            System.out.println("Category '" + categoryName + "' does not exist.");
            System.out.print("Would you like to create it? (y/n): ");
            String resp = scanner.nextLine().trim().toLowerCase();
            if (resp.equals("y") || resp.equals("yes")) {
                System.out.print("Description for new category: ");
                String desc = scanner.nextLine();
                categoryId = categoryDAO.createCategory(categoryName, desc);
                if (categoryId <= 0) {
                    logger.error("Failed to create new category");
                    return;
                }
                System.out.println("Category created with ID " + categoryId);
            } else {
                logger.error("Invalid category name");
                return;
            }
        }


        System.out.print("Enter New Product Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter New Price: ");
        double price = scanner.nextDouble();

        System.out.print("Enter New Quantity: ");
        int quantity = scanner.nextInt();

        System.out.print("Enter New Discount: ");
        double discount = scanner.nextDouble();

        System.out.print("Enter Inventory Threshold: ");
        int threshold = scanner.nextInt();

        scanner.nextLine(); // consume newline

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();



        if (productId <= 0) {
            logger.error("Invalid product ID");
            return;
        }

        if (name == null || name.trim().isEmpty()) {
            logger.error("Product name cannot be empty");
            return;
        }

        if (price <= 0) {
            logger.error("Price must be greater than 0");
            return;
        }

        if (quantity < 0) {
            logger.error("Quantity cannot be negative");
            return;
        }


        Product product = new Product();

        product.setProductId(productId);
        product.setSellerId(sellerId);   // important
        product.setCategoryId(categoryId);
        product.setProductName(name);
        product.setProductPrice(price);
        product.setQuantity(quantity);
        product.setDiscount(discount);
        product.setInventoryThreshold(threshold);
        product.setDescription(description);

        if (quantity == 0) {
            product.setStatus(ProductStatus.OUT_OF_STOCK);
        } else {
            product.setStatus(ProductStatus.AVAILABLE);
        }


        productDAO.updateProduct(product);

        logger.info("Update product request processed");
    }

    public void deleteProduct(int productId) {

        if (productId <= 0) {
            logger.error("Invalid product ID");
            return;
        }

         productDAO.deleteProduct(productId);


    }


    public void viewOrders(int sellerId) {

        List<com.revshop.model.SellerOrder> orders =
                orderDAO.getOrdersBySellerId(sellerId);

        if (orders == null || orders.isEmpty()) {
            logger.warn("No orders found");
            System.out.println("No orders for your products.");
            return;
        }

        // pretty print header
        System.out.println("----------------------------------------------------------------------");
        System.out.printf("%-8s %-10s %-6s %-8s %-8s %-15s %-10s %-20s%n",
                "ORDER", "PRODUCT", "QTY", "PRICE", "SUBTTL", "USER_ID", "USERNAME", "EMAIL");
        System.out.println("----------------------------------------------------------------------");
        for (com.revshop.model.SellerOrder o : orders) {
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


    public void updateStock(int productId, int quantity) {

        if (productId <= 0 || quantity < 0) {
            logger.error("Invalid input values");
            return;
        }

                productDAO.updateStock(productId, quantity);


    }


    public void checkLowStock(int sellerId) {

        List<Product> lowStock =
                productDAO.checkLowStock(sellerId);

        if (lowStock == null || lowStock.isEmpty()) {
            logger.info("No low stock products");
            System.out.println("No low stock products.");
            return;
        }

        System.out.println("Low Stock Products:");
        lowStock.forEach(System.out::println);
    }

    public int getSellerIdByUserId(int userId) {
        if (userId <= 0) return 0;
        return sellerDAO.getSellerIdByUserId(userId);
    }
}