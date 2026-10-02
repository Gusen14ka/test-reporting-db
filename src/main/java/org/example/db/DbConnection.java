package org.example.db;

import org.example.data.ConfigManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public final class DbConnection {
    private static Connection connection;

    private DbConnection(){
    }

    public static Connection get() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                        ConfigManager.getInstance().getCustomConfigSchema().dbUrl(),
                        requireEnv(ConfigManager.getInstance().getCustomConfigSchema().dbUserKey()),
                        requireEnv(ConfigManager.getInstance().getCustomConfigSchema().dbPasswordKey())
                );
            }
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get database connection", e);
        }
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to close database connection", e);
        } finally {
            connection = null;
        }
    }

    private static String requireEnv(String name) {
        String v = System.getenv(name);
        if (v == null) throw new IllegalStateException(name + " env variable is not set (see README)");
        return v;
    }
}
