package com.dpl.einvoice;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseTestController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseTestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/test-db")
    public String testDatabase() {

        Integer result = jdbcTemplate.queryForObject(
                "SELECT 1 FROM dual",
                Integer.class
        );

        return "Oracle connection successful. Result = " + result;
    }
}