package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.enums.ProductStatus;
import com.revshop.model.Product;
import com.revshop.dao.CategoryDAO;
import org.slf4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAO {

    private static Connection connection= DatabaseConfig.getConnection();
    private static Logger logger= LoggerConfig.getLogger(ProductDAO.class);

    private final CategoryDAO categoryDAO = new CategoryDAO();
    public List<Product> getAllProducts(){
        String sql="select * from product";
        List<Product> allProducts=new ArrayList<>();
        try {
            Statement statement=connection.createStatement();
            ResultSet resultSet=statement.executeQuery(sql);


            while(resultSet.next()){
                allProducts.add((new Product(resultSet.getInt(1),
                        resultSet.getInt(2),
                        resultSet.getInt(3),
                        resultSet.getString(4),
                        resultSet.getInt(5),
                        resultSet.getDouble(6),
                        resultSet.getDouble(7),
                        resultSet.getString(8),
                        ProductStatus.valueOf(resultSet.getString(9)), //converting string to enum
                        resultSet.getInt(10),
                        resultSet.getTimestamp(11).toLocalDateTime(), //converting timestamp to localdatetime
                        resultSet.getTimestamp(12).toLocalDateTime())));

            }
            logger.info("All Products Fetched successfully!!!");
        } catch (SQLException e) {
            logger.error("Error creating statement in get all products");
        }
        return allProducts;

    }

    public List<Product> getProductsByCategory(String category){
        List<Product> products=new ArrayList<>();
        String query="select * from product where category=?";
        try {
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setString(1,category);
            ResultSet resultSet=preparedStatement.executeQuery();
            while (resultSet.next()){
                products.add((new Product(resultSet.getInt(1),
                        resultSet.getInt(2),
                        resultSet.getInt(3),
                        resultSet.getString(4),
                        resultSet.getInt(5),
                        resultSet.getDouble(6),
                        resultSet.getDouble(7),
                        resultSet.getString(8),
                        ProductStatus.valueOf(resultSet.getString(9)),
                        resultSet.getInt(10),
                        resultSet.getTimestamp(11).toLocalDateTime(),
                        resultSet.getTimestamp(12).toLocalDateTime())));
                ;
            }
            logger.info("Products Fetched Successfully With category");
        } catch (SQLException e) {
            logger.error("Error fetching products by category!!!");
        }
        return products;
    }
    public Optional<Product> getProductById(int productId){

        String sql="select * from product where product_id=?";
        Product product=null;
        try(PreparedStatement preparedStatement=connection.prepareStatement(sql)){
            preparedStatement.setInt(1,productId);
            ResultSet resultSet=preparedStatement.executeQuery();

            if(resultSet.next()) {

                product = new Product(resultSet.getInt(1),
                        resultSet.getInt(2),
                        resultSet.getInt(3),
                        resultSet.getString(4),
                        resultSet.getInt(5),
                        resultSet.getDouble(6),
                        resultSet.getDouble(7),
                        resultSet.getString(8),
                        ProductStatus.valueOf(resultSet.getString(9)),
                        resultSet.getInt(10),
                        resultSet.getTimestamp(11).toLocalDateTime(),
                        resultSet.getTimestamp(12).toLocalDateTime());
            }
        }catch (SQLException e){
            logger.error("Error fetching data by Id", e);
        }
        return Optional.ofNullable(product);
    }

    public boolean existsById(int productId) {
        return getProductById(productId).isPresent();
    }
    public Optional<List<Product>> searchProductByKeyword(String keyword){
        String sql="select * from product where product_name like ? or description like ?";
        List<Product> products=new ArrayList<>();
        try(PreparedStatement preparedStatement=connection.prepareStatement(sql)){
            preparedStatement.setString(1,'%'+keyword+'%');
            preparedStatement.setString(2,'%'+keyword+'%');
            ResultSet resultSet= preparedStatement.executeQuery();
            while (resultSet.next()){
                products.add((new Product(resultSet.getInt(1),
                        resultSet.getInt(2),
                        resultSet.getInt(3),
                        resultSet.getString(4),
                        resultSet.getInt(5),
                        resultSet.getDouble(6),
                        resultSet.getDouble(7),
                        resultSet.getString(8),
                        ProductStatus.valueOf(resultSet.getString(9)),
                        resultSet.getInt(10),
                        resultSet.getTimestamp(11).toLocalDateTime(),
                        resultSet.getTimestamp(12).toLocalDateTime())));
                ;
            }
            logger.info("Fetched Products success based on keyword!!!");
        }catch (SQLException e){
            logger.error("Error while fetching products based on keyword");
        }
        return Optional.of(products);
    }


    public void addProduct(Product product) {
        if (product == null) {
            logger.error("Product cannot be null");
            return;
        }
        String sql = "INSERT INTO product (seller_id, category_id, product_name, quantity, product_price, discount, description, status, inventory_threshold) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, product.getSellerId());
            int catId = product.getCategory() != null ? product.getCategory().getCategoryId() : product.getCategoryId();
            ps.setInt(2, catId);
            ps.setString(3, product.getProductName());
            ps.setInt(4, product.getQuantity());
            ps.setDouble(5, product.getProductPrice());
            ps.setDouble(6, product.getDiscount());
            ps.setString(7, product.getDescription());
            ps.setString(8, product.getStatus().name());
            ps.setInt(9, product.getInventoryThreshold());
            ps.executeUpdate();
            logger.info("Product added successfully");
        } catch (SQLException e) {
            logger.error("Error adding product", e);
        }
    }


    public void addProduct(Product product,
                           String categoryName,
                           String sellerName) {

        int categoryId = categoryDAO.getCategoryIdByName(categoryName);
        int sellerId = getSellerIdByName(sellerName);

        if (categoryId <= 0 || sellerId <= 0) {
            logger.error("Invalid category or seller name");
            return;
        }

        String sql = "INSERT INTO product (seller_id, category_id, product_name, quantity, product_price, discount, description, status, inventory_threshold) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, sellerId);
            ps.setInt(2, categoryId);
            ps.setString(3, product.getProductName());
            ps.setInt(4, product.getQuantity());
            ps.setDouble(5, product.getProductPrice());
            ps.setDouble(6, product.getDiscount());
            ps.setString(7, product.getDescription());
            ps.setString(8, product.getStatus().name());
            ps.setInt(9, product.getInventoryThreshold());

            ps.executeUpdate();
            logger.info("Product added successfully");

        } catch (SQLException e) {
            logger.error("Error adding product", e);
        }
    }
    public void updateProduct( Product product) {

        String sql = "UPDATE product\n" +
                "            SET category_id=?, product_name=?, quantity=?,\n" +
                "                product_price=?, discount=?, description=?,\n                " +
                "                status=?, inventory_threshold=?\n" +
                "            WHERE product_id=?\n" +
                "            ";


        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setInt(3, product.getQuantity());
            ps.setDouble(4, product.getProductPrice());
            ps.setDouble(5, product.getDiscount());
            ps.setString(6, product.getDescription());
            ps.setString(7, product.getStatus().name());
            ps.setInt(8, product.getInventoryThreshold());
            ps.setInt(9, product.getProductId());

            ps.executeUpdate();
            logger.info("Product updated successfully");
        }
        catch (SQLException e) {
            logger.error("Error in updating product by seller"+e);
        }
    }
    public void updateStock(
            int productId,
            int quantity)  {

        String sql = "UPDATE product\n" +
                "            SET quantity = ?\n" +
                "            WHERE product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.executeUpdate();
            logger.info("Stock Updated Successfully ...");
        } catch (SQLException e) {
            logger.error("Error in updating stock by seller"+e);
        }
    }
    public List<Product> checkLowStock(int sellerId) {

        List<Product> list = new ArrayList<>();

        String sql = " SELECT *\n" +
                "            FROM product\n" +
                "            WHERE seller_id = ?\n" +
                "            AND quantity <= inventory_threshold";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, sellerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("product_id"),
                        rs.getInt("seller_id"),
                        rs.getInt("category_id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("product_price"),
                        rs.getDouble("discount"),
                        rs.getString("description"),
                        ProductStatus.valueOf(rs.getString("status")),
                        rs.getInt("inventory_threshold"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime()
                ));
            }
            logger.info("Low products Fetched Success by seller..");
        }catch (SQLException e) {
            logger.error("Error in fetching low stock by seller"+e);
        }

        return list;
    }

    private int getCategoryIdByName(String categoryName) {
        return categoryDAO.getCategoryIdByName(categoryName);
    }
    private int getSellerIdByName(String sellerName) {

        String sql = "SELECT seller_id FROM seller WHERE business_name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, sellerName);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("seller_id");
            }

        } catch (SQLException e) {
            logger.error("Error fetching seller id", e);
        }

        return -1;
    }

    public int getProductIdByName(String productName) {
        if (productName == null) {
            return -1;
        }
        productName = productName.trim();
        logger.debug("Searching for product [{}]", productName);
        String sql = "SELECT product_id FROM product WHERE LOWER(TRIM(product_name)) = LOWER(TRIM(?))";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, productName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("product_id");
                logger.info("Lookup product '{}' found id {}", productName, id);
                return id;
            } else {
                logger.info("Lookup product '{}' returned no rows", productName);
            }
        } catch (SQLException e) {
            logger.error("Error fetching product id by name", e);
        }
        return -1;
    }

    public void deleteProduct(int productId) {
        String sql = "DELETE FROM product WHERE product_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, productId);
            preparedStatement.executeUpdate();
            logger.info("Product deleted successfully");
        } catch (SQLException e) {
            logger.error("Error deleting product", e);
        }
    }
}
