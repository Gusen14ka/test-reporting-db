package org.example.db.dao;

import org.example.db.entities.Author;
import org.example.db.helpers.QueryExecutor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;


public class AuthorDao extends Dao<Author, Long> {
    private static final String SQL_INSERT = "INSERT INTO author (name, login, email) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE author SET name = ?, login = ?, email = ? WHERE id = ?";
    private static final String SQL_FIND_BY_LOGIN = "SELECT * FROM author WHERE login = ?";

    public AuthorDao() {
        super("author");
    }

    @Override
    protected Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("login"),
                rs.getString("email")
        );
    }

    @Override
    public Long insert(Author author) {
        long id = QueryExecutor.insert(SQL_INSERT, author.getName(), author.getLogin(), author.getEmail());
        author.setId(id);
        return id;
    }

    @Override
    public int update(Author author) {
        return QueryExecutor.update(SQL_UPDATE,
                author.getName(), author.getLogin(), author.getEmail(), author.getId());
    }


    public Optional<Author> findByLogin(String login) {
        return QueryExecutor.selectOne(this::mapRow, SQL_FIND_BY_LOGIN, login);
    }

    public Author getOrCreate(Author author) {
        return findByLogin(author.getLogin()).orElseGet(() -> {
            insert(author);
            return author;
        });
    }
}
