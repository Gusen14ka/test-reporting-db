package org.example.db.dao;

import org.example.db.entities.TestModel;
import org.example.db.helpers.QueryExecutor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;


public class TestDao extends Dao<TestModel, Long> {
    private static final String SQL_INSERT = """
            INSERT INTO test (name, status_id, method_name, project_id, session_id,
                              start_time, end_time, env, browser, author_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE = """
            UPDATE test
            SET name = ?, status_id = ?, method_name = ?, project_id = ?, session_id = ?,
                start_time = ?, end_time = ?, env = ?, browser = ?, author_id = ?
            WHERE id = ?
            """;

    private static final String SQL_FIND_WITH_REPEATED_DIGITS = """
            SELECT * FROM test
            WHERE CAST(id AS CHAR) REGEXP '00|11|22|33|44|55|66|77|88|99'
            LIMIT ?
            """;

    public TestDao() {
        super("test", id -> id);
    }

    @Override
    protected TestModel mapRow(ResultSet rs) throws SQLException {
        TestModel test = new TestModel();
        test.setId(rs.getLong("id"));
        test.setName(rs.getString("name"));
        test.setStatusId(rs.getObject("status_id", Integer.class));
        test.setMethodName(rs.getString("method_name"));
        test.setProjectId(rs.getLong("project_id"));
        test.setSessionId(rs.getLong("session_id"));
        test.setStartTime(rs.getObject("start_time", LocalDateTime.class));
        test.setEndTime(rs.getObject("end_time", LocalDateTime.class));
        test.setEnv(rs.getString("env"));
        test.setBrowser(rs.getString("browser"));
        test.setAuthorId(rs.getObject("author_id", Long.class));
        return test;
    }

    @Override
    public Long insert(TestModel test) {
        long id = QueryExecutor.insert(SQL_INSERT,
                test.getName(),
                test.getStatusId(),
                test.getMethodName(),
                test.getProjectId(),
                test.getSessionId(),
                test.getStartTime(),
                test.getEndTime(),
                test.getEnv(),
                test.getBrowser(),
                test.getAuthorId()
        );
        test.setId(id);
        return id;
    }

    @Override
    public int update(TestModel test) {
        return QueryExecutor.update(SQL_UPDATE,
                test.getName(),
                test.getStatusId(),
                test.getMethodName(),
                test.getProjectId(),
                test.getSessionId(),
                test.getStartTime(),
                test.getEndTime(),
                test.getEnv(),
                test.getBrowser(),
                test.getAuthorId(),
                test.getId()
        );
    }

    @Override
    protected String getInsertSql() {
        return SQL_INSERT;
    }

    @Override
    protected Object[] getInsertParams(TestModel entity) {
        return new Object[]{
                entity.getName(),
                entity.getStatusId(),
                entity.getMethodName(),
                entity.getProjectId(),
                entity.getSessionId(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getEnv(),
                entity.getBrowser(),
                entity.getAuthorId()
        };
    }

    public List<TestModel> findWithRepeatedDigitsInId(int limit) {
        return QueryExecutor.select(this::mapRow, SQL_FIND_WITH_REPEATED_DIGITS, limit);
    }
}
