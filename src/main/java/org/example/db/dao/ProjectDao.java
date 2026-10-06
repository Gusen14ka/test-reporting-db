package org.example.db.dao;

import org.example.db.entities.Project;

import java.util.Optional;


public class ProjectDao extends Dao<Project, Long> {
    private static final String FIND_BY_NAME = "/project/find_by_name.sql";

    public ProjectDao() {
        super(Project.class, id -> id);
    }

    public Optional<Project> findByName(String name) {
        return selectOne(FIND_BY_NAME, name);
    }

    public Project getOrCreate(String name) {
        return findByName(name).orElseGet(() -> {
            Project project = new Project(name);
            insert(project);
            return project;
        });
    }
}
