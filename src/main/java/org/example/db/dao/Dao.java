package org.example.db.dao;

import org.example.db.entities.Entity;
import org.example.db.helpers.QueryExecutor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;


public abstract class Dao<T extends Entity<K>, K> {
    private final String sqlFindById;
    private final String sqlFindAll;
    private final String sqlDeleteById;
    private final String sqlFindByIdsTemplate;
    private final String sqlDeleteByIdsTemplate;

    protected final String tableName;
    protected final Function<Long, K> keyMapper;


    protected Dao(String tableName, Function<Long, K> keyMapper) {
        this.tableName = tableName;
        sqlFindById = "SELECT * FROM %s WHERE id = ?".formatted(tableName);
        sqlFindAll = "SELECT * FROM %s".formatted(tableName);
        sqlDeleteById = "DELETE FROM %s WHERE id = ?".formatted(tableName);
        sqlFindByIdsTemplate = "SELECT * FROM " + tableName + " WHERE id IN (%s)";
        sqlDeleteByIdsTemplate = "DELETE FROM " + tableName + " WHERE id IN (%s)";

        this.keyMapper = keyMapper;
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

    public List<T> findByIds(List<K> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return QueryExecutor.select(this::mapRow,
                sqlFindByIdsTemplate.formatted(placeholders(ids.size())),
                ids.toArray());
    }

    public int deleteByIds(List<K> ids) {
        if (ids.isEmpty()) {
            return 0;
        }
        return QueryExecutor.update(
                sqlDeleteByIdsTemplate.formatted(placeholders(ids.size())),
                ids.toArray());
    }

    public K insert(T entity) {
        K id = keyMapper.apply(
                QueryExecutor.insert(getInsertSql(), getInsertParams(entity))
        );
        entity.setId(id);
        return id;
    }

    public List<K> insertAll(List<T> entities) {
        List<Long> rawIds = QueryExecutor.insertBatch(
                getInsertSql(),
                entities.stream().map(this::getInsertParams).toList()
        );
        List<K> mappedIds = rawIds.stream()
                .map(keyMapper)
                .toList();
        for (int i = 0; i < entities.size(); i++) {
            entities.get(i).setId(mappedIds.get(i));
        }
        return mappedIds;
    }

    public abstract int update(T entity);

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected abstract String getInsertSql();
    protected abstract Object[] getInsertParams(T entity);

    private static String placeholders(int count) {
        return String.join(", ", Collections.nCopies(count, "?"));
    }
}
