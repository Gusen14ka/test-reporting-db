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
@Table(name = "status")
public class Status implements Entity<Integer> {
    @Id
    @Column
    private Integer id;

    @Column
    private String name;
}
