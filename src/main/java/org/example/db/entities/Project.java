package org.example.db.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project implements Entity<Long> {
    private Long id;
    private String name;

    public Project(String name) {
        this.name = name;
    }
}
