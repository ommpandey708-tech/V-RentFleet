package com.vrentfleet.backend.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC Connection helper that loads credentials from database/db.properties.
 */
public class DBConnection {
    private static final String CONFIG_FILE = "database" + File.separator + "db.properties";
    private static String url;
    private static String user;
    private static String password;
    private static boolean configLoaded = false;

    private static void loadConfig() throws SQLException {
        if (configLoaded) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
            configLoaded = true;
        } catch (IOException e) {
            throw new SQLException("Could not read " + CONFIG_FILE + ": " + e.getMessage(), e);
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver not found. Please place mysql-connector-j-*.jar inside the 'lib' folder.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        loadConfig();
        return DriverManager.getConnection(url, user, password);
    }
}
