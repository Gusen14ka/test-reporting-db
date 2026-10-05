package org.example.db;

import org.example.data.ConfigManager;
import org.example.exceptions.DbException;
import org.example.utils.EnvUtils;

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
                var config = ConfigManager.getInstance().getCustomConfigSchema().db();
                String exceptionMessage = "%s env variable is not set (see README)";
                connection = DriverManager.getConnection(
                        config.url(),
                        EnvUtils.getEnv(config.userKey()).orElseThrow(() -> new DbException(exceptionMessage.formatted(config.userKey()))),
                        EnvUtils.getEnv(config.passwordKey()).orElseThrow(() -> new DbException(exceptionMessage.formatted(config.passwordKey())))
                );
            }
            return connection;
        } catch (SQLException exception) {
            throw new DbException("Failed to get database connection", exception);
        }
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException exception) {
            throw new DbException("Failed to close database connection", exception);
        } finally {
            connection = null;
        }
    }
}
