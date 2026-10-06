package org.example.db.entities;

public interface Entity<K> {
    K getId();

    void setId(K id);
}
