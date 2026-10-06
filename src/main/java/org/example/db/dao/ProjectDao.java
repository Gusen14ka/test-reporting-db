package org.example.db.dao;

import org.example.db.entities.Project;
import org.example.db.helpers.QueryExecutor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;


public class ProjectDao extends Dao<Project, Long> {
    private static final String SQL_INSERT = "INSERT INTO project (name) VALUES (?)";
    private static final String SQL_UPDATE = "UPDATE project SET name = ? WHERE id = ?";
    private static final String SQL_FIND_BY_NAME = "SELECT * FROM project WHERE name = ?";

    public ProjectDao() {
        super("project", id -> id);
    }

    @Override
    protected Project mapRow(ResultSet rs) throws SQLException {
        return new Project(
                rs.getLong("id"),
                rs.getString("name"));
    }

    @Override
    public int update(Project project) {
        return QueryExecutor.update(SQL_UPDATE, project.getName(), project.getId());
    }

    @Override
    protected String getInsertSql() {
        return SQL_INSERT;
    }

    @Override
    protected Object[] getInsertParams(Project entity) {
        return new Object[]{
                entity.getName()
        };
    }

    public Optional<Project> findByName(String name) {
        return QueryExecutor.selectOne(this::mapRow, SQL_FIND_BY_NAME, name);
    }

    public Project getOrCreate(String name) {
        return findByName(name).orElseGet(() -> {
            Project project = new Project(name);
            insert(project);
            return project;
        });
    }
}
