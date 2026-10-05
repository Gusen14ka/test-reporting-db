package org.example.db.dao;

import org.example.db.DbConnection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;


public abstract class Dao<T, K> {
    private final static String SQL_FIND_BY_ID = "SELECT * FROM %s WHERE id = ?";
    private final static String SQL_FIND_ALL = "SELECT * FROM %s";
    private final static String SQL_DELETE_BY_ID = "DELETE FROM %s WHERE id = ?";

    protected final String tableName;

    protected Dao(String tableName) {
        this.tableName = tableName;
    }

    public Optional<T> findById(K id) {
        var conn = DbConnection.get();
        try (var stmt = conn.prepareStatement(String.format(SQL_FIND_BY_ID, tableName))) {
            stmt.setObject(1, id);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.ofNullable(mapRow(rs));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to find by id in table " + tableName, exception);
        }
    }

    protected abstract T mapRow(ResultSet rs) throws SQLException;
}
