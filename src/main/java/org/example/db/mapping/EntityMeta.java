package org.example.db.mapping;

import lombok.Getter;
import org.example.db.annotations.Column;
import org.example.db.annotations.Id;
import org.example.db.annotations.Table;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


public final class EntityMeta<T> {
    private static final Map<Class<?>, EntityMeta<?>> CACHE = new HashMap<>();

    private final Class<T> entityClass;
    private final Constructor<T> constructor;
    @Getter
    private final String tableName;
    private final ColumnMeta idColumn;
    private final List<ColumnMeta> updatableColumns;
    private final List<ColumnMeta> insertableColumns;

    @Getter
    private final String insertColumns;
    @Getter
    private final String insertPlaceholders;
    @Getter
    private final String updateAssignments;

    private EntityMeta(Class<T> entityClass) {
        this.entityClass = entityClass;
        this.constructor = findNoArgsConstructor();
        this.tableName = readTableName();

        ColumnMeta id = null;
        List<ColumnMeta> updatable = new ArrayList<>();
        List<ColumnMeta> insertable = new ArrayList<>();
        for (Field field : entityClass.getDeclaredFields()) {
            Column column = field.getAnnotation(Column.class);
            if (column == null) {
                continue;
            }

            if (field.getType().isPrimitive()) {
                throw error(
                        "field '%s' must use a wrapper type, not primitive"
                                .formatted(field.getName())
                );
            }
            field.setAccessible(true);

            ColumnMeta meta = new ColumnMeta(field, column.name().isEmpty() ? field.getName() : column.name());
            if (field.isAnnotationPresent(Id.class)) {
                if (id != null) {
                    throw error("more than one @Id");
                }
                id = meta;
                continue;
            }

            if (column.insertable()) {
                insertable.add(meta);
            }
            updatable.add(meta);
        }

        if (id == null) {
            throw error("has no @Id");
        }
        if (updatable.isEmpty()) {
            throw error("has no columns except @Id");
        }

        this.idColumn = id;
        this.updatableColumns = List.copyOf(updatable);
        this.insertableColumns = List.copyOf(insertable);
        checkUniqueColumnsName();

        this.insertColumns = join(insertableColumns, ColumnMeta::name);
        this.insertPlaceholders = join(insertableColumns, c -> "?");
        this.updateAssignments = join(updatableColumns, c -> "%s = ?".formatted(c.name()));
    }

    @SuppressWarnings("unchecked")
    public static <T> EntityMeta<T> of(Class<T> entityClass) {
        return (EntityMeta<T>) CACHE.computeIfAbsent(
                entityClass,
                EntityMeta::new
        );
    }

    private static String join(List<ColumnMeta> columns, Function<ColumnMeta, String> mapper) {
        return columns.stream()
                .map(mapper)
                .collect(Collectors.joining(", "));
    }

    public String getIdColumnName() {
        return idColumn.name();
    }

    public Object[] getInsertValues(T entity) {
        return insertableColumns.stream()
                .map(c -> readField(c, entity))
                .toArray();
    }

    public Object[] getUpdateValues(T entity) {
        List<Object> values = new ArrayList<>(updatableColumns.size() + 1);
        for (ColumnMeta column : updatableColumns) {
            values.add(readField(column, entity));
        }
        values.add(readField(idColumn, entity));
        return values.toArray();
    }

    public T mapRow(ResultSet rs) throws SQLException {
        try {
            T entity = constructor.newInstance();
            writeField(idColumn, entity, rs);
            for (ColumnMeta column : updatableColumns) {
                writeField(column, entity, rs);
            }
            return entity;
        } catch (ReflectiveOperationException e) {
            throw error("can't create instance: " + e.getMessage());
        }
    }

    private void writeField(ColumnMeta column, T entity, ResultSet rs)
            throws SQLException, IllegalAccessException {
        column.field().set(
                entity,
                rs.getObject(
                        column.name(), column.field().getType()
                )
        );
    }

    private Object readField(ColumnMeta column, T entity) {
        try {
            return column.field().get(entity);
        } catch (IllegalAccessException e) {
            throw error(
                    "can't read field '%s'"
                            .formatted(column.field().getName())
            );
        }
    }

    private void checkUniqueColumnsName() {
        Set<String> seen = new HashSet<>();
        seen.add(idColumn.name());
        for (ColumnMeta column : updatableColumns) {
            if (!seen.add(column.name())) {
                throw error(
                        "duplicate column '%s'".formatted(column.name())
                );
            }
        }
    }

    private Constructor<T> findNoArgsConstructor() {
        try {
            Constructor<T> c = entityClass.getDeclaredConstructor();
            c.setAccessible(true);
            return c;
        } catch (NoSuchMethodException exception) {
            throw error("has no no-args constructor");
        }
    }

    private String readTableName() {
        Table table = entityClass.getAnnotation(Table.class);
        if (table == null) {
            throw error("has no @Table");
        }
        if (table.name().isBlank()) {
            throw error("has empty @Table name");
        }
        return table.name();
    }

    private IllegalStateException error(String message) {
        return new IllegalStateException(
                "%s: %s".formatted(entityClass.getName(), message)
        );
    }

    private record ColumnMeta(
            Field field,
            String name
    ) {
    }
}
