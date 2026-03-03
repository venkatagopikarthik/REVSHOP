package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.ProductDAO;
import com.revshop.dao.CategoryDAO;
import com.revshop.enums.ProductStatus;
import com.revshop.model.Product;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ProductService {

    private static final Logger logger =
            LoggerConfig.getLogger(ProductService.class);

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final Scanner scanner = new Scanner(System.in);


    public void getAllProducts() {

        List<Product> products = productDAO.getAllProducts();

        if (products == null || products.isEmpty()) {
            logger.warn("No products available");
            return;
        }

        printProductTable(products);
    }


    public void searchProduct(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            logger.warn("Keyword cannot be empty");
            return;
        }

        Optional<List<Product>> optionalProducts =
                productDAO.searchProductByKeyword(keyword);

        if (optionalProducts==null) {
            logger.warn("No matching products found");
            return;
        }

        List<Product> products = optionalProducts.get();

        if (products.isEmpty()) {
            logger.warn("No matching products found");
            return;
        }

        printProductTable(products);
    }

    /**
     * Add a product for the given seller. Builds a Product from console input and calls DAO.
     * Matches ProductDAO.addProduct(Product product).
     */
    public void addProduct(int sellerId) {
        if (sellerId <= 0) {
            logger.error("Invalid seller ID");
            return;
        }
        System.out.print("Enter Product Name: ");
        String name = scanner.nextLine();
        // always collect full category details from user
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
        System.out.print("Enter Price: ");
        double price = scanner.nextDouble();
        System.out.print("Enter Quantity: ");
        int quantity = scanner.nextInt();
        System.out.print("Enter Discount: ");
        double discount = scanner.nextDouble();
        System.out.print("Enter Inventory Threshold: ");
        int threshold = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Description: ");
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
        if (threshold < 0) {
            logger.error("Inventory threshold cannot be negative");
            return;
        }

        Product product = new Product();
        product.setSellerId(sellerId);
        product.setCategoryId(categoryId);
        // also set category object for reference
        com.revshop.model.Category cat = new com.revshop.model.Category();
        cat.setCategoryId(categoryId);
        cat.setCategoryName(categoryName);
        cat.setDescription(categoryDesc);
        product.setCategory(cat);
        product.setProductName(name);
        product.setProductPrice(price);
        product.setQuantity(quantity);
        product.setDiscount(discount);
        product.setDescription(description);
        product.setStatus(ProductStatus.AVAILABLE);
        product.setInventoryThreshold(threshold);

        productDAO.addProduct(product);
        logger.info("Product added successfully");
    }


    public void updateStock(int productId, int quantity) {

        if (productId <= 0) {
            logger.error("Invalid product ID");
            return;
        }

        if (quantity < 0) {
            logger.error("Quantity cannot be negative");
            return;
        }


                productDAO.updateStock(productId, quantity);


    }



    public void checkLowStock(int sellerId) {
        if (sellerId <= 0) {
            logger.error("Invalid seller ID");
            return;
        }
        List<Product> lowStockProducts = productDAO.checkLowStock(sellerId);

        if (lowStockProducts == null || lowStockProducts.isEmpty()) {
            logger.info("No low stock products");
            System.out.println("No low stock products.");
            return;
        }

        System.out.println("\nLOW STOCK PRODUCTS:");
        printProductTable(lowStockProducts);
    }


    private void printProductTable(List<Product> products) {

        System.out.println(
                "-------------------------------------------------------------------------------");
        System.out.printf(
                "%-5s %-20s %-10s %-8s %-10s %-10s%n",
                "ID", "NAME", "PRICE", "QTY",
                "DISCOUNT", "STATUS");
        System.out.println(
                "-------------------------------------------------------------------------------");

        for (Product product : products) {

            System.out.printf(
                    "%-5d %-20s %-10.2f %-8d %-10.2f %-10s%n",
                    product.getProductId(),
                    product.getProductName(),
                    product.getProductPrice(),
                    product.getQuantity(),
                    product.getDiscount(),
                    product.getStatus().name()
            );
        }

        System.out.println(
                "-------------------------------------------------------------------------------");
    }
}