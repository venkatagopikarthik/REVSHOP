package com.revshop.dao;

import com.revshop.config.DatabaseConfig;

import java.sql.*;

import com.revshop.config.LoggerConfig;
import com.revshop.model.User;
import org.slf4j.Logger;

public class UserDAO {
    private static  Connection connection= DatabaseConfig.getConnection();
    private static final Logger logger= LoggerConfig.getLogger(UserDAO.class);

    public boolean registerUser(User user) {

        String sql = "INSERT INTO `users` (user_name, email, password, role, phone_number) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole().toString());
            statement.setLong(5, user.getPhoneNumber());

            int rows = statement.executeUpdate();
            if (rows > 0) {
                logger.info("User created successfully");
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating user in registerUser", e);
        }
        return false;
    }

    public int getUserIdByEmail(String email) {

        String sql = "SELECT user_id FROM `users` WHERE email = ?";
        int userId = 0;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                userId = rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error fetching user id by email", e);
        }

        return userId;
    }
    public boolean loginUser(String email,String password) {
        String query="select * from `users` where email=? and password=?";
        boolean isValidCredenials=false;
        try( PreparedStatement preparedStatement=connection.prepareStatement(query)) {

            preparedStatement.setString(1,email);
            preparedStatement.setString(2,password);
            ResultSet resultSet=preparedStatement.executeQuery();
            if(resultSet.next()){
                isValidCredenials=true;
            }
            logger.info("Credentials validated successful");
        } catch (SQLException e) {
           logger.error("Error in loginUser", e);
        }
        return isValidCredenials;

    }
    public boolean changePassword(String email,String oldPassword,String newPassword){
        String sql="update `users` set password=? where email=? and password=?";
        int count=0;
        try(PreparedStatement preparedStatement=connection.prepareStatement(sql)){
            preparedStatement.setString(1,newPassword);
            preparedStatement.setString(2,email);
            preparedStatement.setString(3,oldPassword);
          count=  preparedStatement.executeUpdate();
          if(count==1) {
              logger.info("Password changed Success!!");
          }
        }catch (SQLException e){
            logger.error("Error in change password!!!!", e);
        }
        return count==1;

    }
    public boolean forgotPasswordUpdate(String email,String newPassword){
        String sql="update `users` set password=? where email=?";
        int count=0;
        try(PreparedStatement preparedStatement=connection.prepareStatement(sql)){
            preparedStatement.setString(1,newPassword);
            preparedStatement.setString(2,email);

            count=  preparedStatement.executeUpdate();
            if(count==1) {
                logger.info("Changed password with forgotten password");
            }
        }catch (SQLException e){
            logger.error("Error in forgot and update password!!!!", e);
        }
        return count==1;
    }
}
