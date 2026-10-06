package org.example.db.helpers;

import org.example.db.DbConnection;
import org.example.db.dao.RowMapper;
import org.example.exceptions.DbException;
import org.example.logger.Log;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public final class QueryExecutor {
    private static final String LOG_NAME = "QueryExecutor";
    private static final String LOG_TEMPLATE = "Executing query: %s";
    private static final String EXCEPTION_TEMPLATE = "Failed to execute query: %s";

    private QueryExecutor() {
    }

    public static <T> List<T> select(RowMapper<T> mapper, String sql, Object... params) {
        Log.write(LOG_NAME, LOG_TEMPLATE.formatted(sql));
        try (var stmt = prepareStatement(sql, params);
             var rs = stmt.executeQuery()
        ) {
            var result = new ArrayList<T>();
            while (rs.next()) {
                result.add(mapper.mapRow(rs));
            }
            return result;
        } catch (SQLException exception) {
            throw new DbException(EXCEPTION_TEMPLATE.formatted(sql), exception);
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
        Log.write(LOG_NAME, LOG_TEMPLATE.formatted(sql));
        try (var stmt = prepareStatement(sql, params)) {
            return stmt.executeUpdate();
        } catch (SQLException exception) {
            throw new DbException(EXCEPTION_TEMPLATE.formatted(sql), exception);
        }
    }

    public static long insert(String sql, Object... params) {
        Log.write(LOG_NAME, LOG_TEMPLATE.formatted(sql));
        try (var stmt = prepareStatementWithStateParam(sql, PreparedStatement.RETURN_GENERATED_KEYS, params)) {
            stmt.executeUpdate();
            try (var rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                } else {
                    throw new DbException(EXCEPTION_TEMPLATE.formatted(sql));
                }
            }
        } catch (SQLException exception) {
            throw new DbException(EXCEPTION_TEMPLATE.formatted(sql), exception);
        }
    }

    public static List<Long> insertBatch(String sql, List<Object[]> paramsList) {
        Log.write(LOG_NAME, LOG_TEMPLATE.formatted(sql));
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
                if (generatedKeys.size() != paramsList.size()) {
                    throw new DbException(EXCEPTION_TEMPLATE.formatted(sql));
                }
                return generatedKeys;
            }
        } catch (SQLException exception) {
            throw new DbException(EXCEPTION_TEMPLATE.formatted(sql), exception);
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
