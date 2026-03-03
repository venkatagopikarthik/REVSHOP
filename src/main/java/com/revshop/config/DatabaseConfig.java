package com.revshop.config;

import org.slf4j.Logger;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    //singleton pattern - design patterns
    private static final String URL="jdbc:mysql://localhost:3306/revshop";
    private static final String USER="root";
    private static final  String PASSWORD="gopikarthik2003";
    // no cached connection; always return a new one so callers can safely close
    // without affecting other components.
    private DatabaseConfig(){}
    private static final Logger log=LoggerConfig.getLogger(DatabaseConfig.class);
   public static Connection getConnection()  {
       try {
           Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
           log.info("New database connection created");
           return conn;
       } catch (SQLException e) {
          log.error("Error while creating DB connection",e);
          return null;
       }
   }
}
