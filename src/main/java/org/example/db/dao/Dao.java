package org.example.db.dao;

import org.example.db.entities.Entity;
import org.example.db.helpers.QueryExecutor;
import org.example.db.mapping.EntityMeta;
import org.example.db.mapping.SqlLoader;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;


public abstract class Dao<T extends Entity<K>, K> {
    private static final String FIND_BY_ID = "/crud/find_by_id.sql";
    private static final String FIND_ALL = "/crud/find_all.sql";
    private static final String FIND_BY_IDS = "/crud/find_by_ids.sql";
    private static final String INSERT = "/crud/insert.sql";
    private static final String UPDATE = "/crud/update.sql";
    private static final String DELETE_BY_ID = "/crud/delete_by_id.sql";
    private static final String DELETE_BY_IDS = "/crud/delete_by_ids.sql";

    protected final EntityMeta<T> meta;
    private final Function<Long, K> keyMapper;

    protected Dao(Class<T> entityClass, Function<Long, K> keyMapper) {
        this.meta = EntityMeta.of(entityClass);
        this.keyMapper = keyMapper;
    }

    private static String placeholders(int count) {
        return String.join(", ", Collections.nCopies(count, "?"));
    }

    public Optional<T> findById(K id) {
        return selectOne(FIND_BY_ID, id);
    }

    public List<T> findAll() {
        return select(FIND_ALL);
    }

    public List<T> findByIds(List<K> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        String query = sql(FIND_BY_IDS).replace("{ids}", placeholders(ids.size()));
        return QueryExecutor.select(meta::mapRow, query, ids.toArray());
    }

    public K insert(T entity) {
        K id = keyMapper.apply(QueryExecutor.insert(insertSql(), meta.getInsertValues(entity)));
        entity.setId(id);
        return id;
    }

    public List<K> insertAll(List<T> entities) {
        List<K> ids = QueryExecutor.insertBatch(
                        insertSql(),
                        entities.stream().map(meta::getInsertValues).toList())
                .stream()
                .map(keyMapper)
                .toList();
        for (int i = 0; i < entities.size(); i++) {
            entities.get(i).setId(ids.get(i));
        }
        return ids;
    }

    public int update(T entity) {
        String query = sql(UPDATE).replace("{assignments}", meta.getUpdateAssignments());
        return QueryExecutor.update(query, meta.getUpdateValues(entity));
    }

    public int deleteById(K id) {
        return QueryExecutor.update(sql(DELETE_BY_ID), id);
    }

    public int deleteByIds(List<K> ids) {
        if (ids.isEmpty()) {
            return 0;
        }
        String query = sql(DELETE_BY_IDS).replace("{ids}", placeholders(ids.size()));
        return QueryExecutor.update(query, ids.toArray());
    }

    protected Optional<T> selectOne(String path, Object... params) {
        return QueryExecutor.selectOne(meta::mapRow, sql(path), params);
    }

    protected List<T> select(String path, Object... params) {
        return QueryExecutor.select(meta::mapRow, sql(path), params);
    }

    protected String sql(String path) {
        return SqlLoader.load(path)
                .replace("{table}", meta.getTableName())
                .replace("{id}", meta.getIdColumnName());
    }

    private String insertSql() {
        return sql(INSERT)
                .replace("{columns}", meta.getInsertColumns())
                .replace("{placeholders}", meta.getInsertPlaceholders());
    }
}
