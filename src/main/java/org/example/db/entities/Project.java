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
@Table(name = "project")
public class Project implements Entity<Long> {
    @Id
    @Column
    private Long id;

    @Column
    private String name;

    public Project(String name) {
        this.name = name;
    }
}
