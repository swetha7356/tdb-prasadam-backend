package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Asks H2 for the query plan of the two common searches and checks it uses an index, not a table scan. */
@SpringBootTest
class OrderSearchIndexTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void dateAndStatusSearchUsesIndex() {
        String plan = explain("SELECT id FROM prasadam_order WHERE temple_code = 'SBM' "
                + "AND collection_date = DATE '2026-12-23' AND status = 'PLACED' ORDER BY id LIMIT 20");
        assertThat(plan).containsIgnoringCase("IDX_ORDER_TEMPLE_DATE_STATUS");
    }

    @Test
    void phoneSearchUsesIndex() {
        String plan = explain("SELECT id FROM prasadam_order WHERE temple_code = 'SBM' "
                + "AND phone = '9876543210' ORDER BY id LIMIT 20");
        assertThat(plan).containsIgnoringCase("IDX_ORDER_TEMPLE_PHONE");
    }

    private String explain(String sql) {
        return jdbcTemplate.queryForObject("EXPLAIN " + sql, String.class);
    }
}
