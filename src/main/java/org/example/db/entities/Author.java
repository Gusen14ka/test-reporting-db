package org.example.db.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.db.annotations.Column;
import org.example.db.annotations.Id;
import org.example.db.annotations.Table;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "author")
public class Author implements Entity<Long> {
    @Id
    @Column
    private Long id;

    @Column
    private String name;

    @Column
    private String login;

    @Column
    private String email;

    public Author(String name, String login, String email) {
        this.name = name;
        this.login = login;
        this.email = email;
    }
}
