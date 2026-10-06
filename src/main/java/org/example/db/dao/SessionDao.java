package org.example.db.dao;

import org.example.db.entities.Session;
import org.example.db.helpers.QueryExecutor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;


public class SessionDao extends Dao<Session, Long> {
    private static final String SQL_INSERT = """
            INSERT INTO session (session_key, build_number)
            VALUES (?, ?)
            """;

    private static final String SQL_UPDATE = """
            UPDATE session
            SET session_key = ?, created_time = ?, build_number = ?
            WHERE id = ?
            """;

    public SessionDao() {
        super("session", id -> id);
    }

    @Override
    public int update(Session entity) {
        return QueryExecutor.update(SQL_UPDATE,
                entity.getSessionKey(),
                entity.getCreatedTime(),
                entity.getBuildNumber(),
                entity.getId()
        );
    }

    @Override
    protected String getInsertSql() {
        return SQL_INSERT;
    }

    @Override
    protected Object[] getInsertParams(Session entity) {
        return new Object[]{
                entity.getSessionKey(),
                entity.getBuildNumber()
        };
    }

    @Override
    protected Session mapRow(ResultSet rs) throws SQLException {
        return new Session(
                rs.getLong("id"),
                rs.getString("session_key"),
                rs.getObject("created_time", LocalDateTime.class),
                rs.getLong("build_number")
        );
    }
}
