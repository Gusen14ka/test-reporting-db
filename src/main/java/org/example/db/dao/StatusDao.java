package org.example.db.dao;

import org.example.db.entities.Status;
import org.example.db.helpers.QueryExecutor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;


public class StatusDao extends Dao<Status, Integer> {
    private static final String SQL_INSERT = "INSERT INTO status (name) VALUES (?)";
    private static final String SQL_UPDATE = "UPDATE status SET name = ? WHERE id = ?";
    private static final String SQL_FIND_BY_NAME = "SELECT * FROM status WHERE name = ?";

    public StatusDao() {
        super("status");
    }

    @Override
    protected Status mapRow(ResultSet rs) throws SQLException {
        return new Status(
                rs.getInt("id"),
                rs.getString("name")
        );
    }

    @Override
    public Integer insert(Status status) {
        int id = Math.toIntExact(QueryExecutor.insert(SQL_INSERT, status.getName()));
        status.setId(id);
        return id;
    }

    @Override
    public int update(Status status) {
        return QueryExecutor.update(SQL_UPDATE, status.getName(), status.getId());
    }

    public Optional<Status> findByName(String name) {
        return QueryExecutor.selectOne(this::mapRow, SQL_FIND_BY_NAME, name);
    }
}
