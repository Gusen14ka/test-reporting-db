package org.example.db.dao;

import org.example.db.helpers.QueryExecutor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


public abstract class Dao<T, K> {
    private final String sqlFindById;
    private final String sqlFindAll;
    private final String sqlDeleteById;

    protected final String tableName;


    protected Dao(String tableName) {
        this.tableName = tableName;
        sqlFindById = "SELECT * FROM %s WHERE id = ?".formatted(tableName);
        sqlFindAll = "SELECT * FROM %s".formatted(tableName);
        sqlDeleteById = "DELETE FROM %s WHERE id = ?".formatted(tableName);
    }

    public Optional<T> findById(K id) {
        return QueryExecutor.selectOne(this::mapRow, sqlFindById, id);
    }

    public List<T> findAll() {
        return QueryExecutor.select(this::mapRow, sqlFindAll);
    }

    public int deleteById(K id) {
        return QueryExecutor.update(sqlDeleteById, id);
    }

    public abstract K insert(T entity);

    public abstract int update(T entity);

    protected abstract T mapRow(ResultSet rs) throws SQLException;
}
