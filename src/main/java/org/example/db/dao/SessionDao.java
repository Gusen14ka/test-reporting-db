package org.example.db.dao;

import org.example.db.entities.Session;


public class SessionDao extends Dao<Session, Long> {
    public SessionDao() {
        super(Session.class, id -> id);
    }
}
