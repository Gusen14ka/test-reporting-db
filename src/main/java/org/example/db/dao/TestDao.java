package org.example.db.dao;

import org.example.db.entities.TestModel;

import java.util.List;


public class TestDao extends Dao<TestModel, Long> {
    private static final String FIND_WITH_REPEATED_DIGITS = "/test/find_with_repeated_digits.sql";

    public TestDao() {
        super(TestModel.class, id -> id);
    }

    public List<TestModel> findWithRepeatedDigitsInId(int limit) {
        return select(FIND_WITH_REPEATED_DIGITS, limit);
    }
}
