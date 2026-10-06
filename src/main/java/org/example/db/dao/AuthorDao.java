package org.example.db.dao;

import org.example.db.entities.Author;

import java.util.Optional;


public class AuthorDao extends Dao<Author, Long> {
    private static final String FIND_BY_LOGIN = "/author/find_by_login.sql";

    public AuthorDao() {
        super(Author.class, id -> id);
    }

    public Optional<Author> findByLogin(String login) {
        return selectOne(FIND_BY_LOGIN, login);
    }

    public Author getOrCreate(Author author) {
        return findByLogin(author.getLogin()).orElseGet(() -> {
            insert(author);
            return author;
        });
    }
}
