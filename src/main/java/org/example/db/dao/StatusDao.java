package org.example.db.dao;

import org.example.db.entities.Status;

import java.util.Optional;


public class StatusDao extends Dao<Status, Integer> {
    private static final String FIND_BY_NAME = "/status/find_by_name.sql";

    public StatusDao() {
        super(Status.class, Math::toIntExact);
    }

    public Optional<Status> findByName(String name) {
        return selectOne(FIND_BY_NAME, name);
    }
}
