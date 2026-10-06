package org.example.db.helpers;

import org.example.db.DbConnection;
import org.example.db.dao.RowMapper;
import org.example.exceptions.DbException;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;


public final class QueryExecutor {
    private QueryExecutor() {
    }

    public static <T> List<T> select(RowMapper<T> mapper, String sql, Object... params) {
        try (var stmt = prepareStatement(sql, params);
             var rs = stmt.executeQuery()
        ) {
            var result = new ArrayList<T>();
            while (rs.next()) {
                result.add(mapper.mapRow(rs));
            }
            return result;
        } catch (SQLException exception) {
            throw new DbException("Failed to execute select query: " + sql, exception);
        }
    }

    public static <T> Optional<T> selectOne(RowMapper<T> mapper, String sql, Object... params) {
        List<T> results = select(mapper, sql, params);
        if (results.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(results.getFirst());
        }
    }

    public static int update(String sql, Object... params) {
        try (var stmt = prepareStatement(sql, params)) {
            return stmt.executeUpdate();
        } catch (SQLException exception) {
            throw new DbException("Failed to execute update query: " + sql, exception);
        }
    }

    public static long insert(String sql, Object... params) {
        try (var stmt = prepareStatementWithStateParam(sql, PreparedStatement.RETURN_GENERATED_KEYS, params)) {
            stmt.executeUpdate();
            try (var rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                } else {
                    throw new DbException("No generated key for: " + sql, null);
                }
            }
        } catch (SQLException exception) {
            throw new DbException("Failed to execute insert query: " + sql, exception);
        }
    }

    public static List<Long> insertBatch(String sql, List<Object[]> paramsList) {
        if (paramsList.isEmpty()) {
            return List.of();
        }
        try (var stmt = prepareStatementWithStateParam(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            for (Object[] params : paramsList) {
                setParameters(stmt, params);
                stmt.addBatch();
            }
            stmt.executeBatch();
            try (var rs = stmt.getGeneratedKeys()) {
                var generatedKeys = new ArrayList<Long>();
                while (rs.next()) {
                    generatedKeys.add(rs.getLong(1));
                }
                return generatedKeys;
            }
        } catch (SQLException exception) {
            throw new DbException("Failed to execute batch insert query: " + sql, exception);
        }
    }

    private static PreparedStatement prepareStatement(String sql, Object... params) throws java.sql.SQLException {
        return prepareStatementWithStateParam(sql, PreparedStatement.NO_GENERATED_KEYS, params);
    }

    private static PreparedStatement prepareStatementWithStateParam(String sql, int state_param, Object... params) throws java.sql.SQLException {
        var stmt = DbConnection.get().prepareStatement(sql, state_param);
        try {
            setParameters(stmt, params);
            return stmt;
        } catch (SQLException exception) {
            stmt.close();
            throw exception;
        }
    }

    private static void setParameters(PreparedStatement stmt, Object... params) throws java.sql.SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }
}
