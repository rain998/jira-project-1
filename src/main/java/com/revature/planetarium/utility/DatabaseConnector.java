package com.revature.planetarium.utility;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.sqlite.SQLiteConfig;

public class DatabaseConnector {

    public static Connection getConnection() throws SQLException {
        //Creates an object that allows you to configure SQLite database settings.
        SQLiteConfig config = new SQLiteConfig();
        //Ensures SQLite enforces foreign key constraints.
        config.enforceForeignKeys(true);
        String url = AppConfig.DATABASE_URL;
        return DriverManager.getConnection(url, config.toProperties());
    }

}
