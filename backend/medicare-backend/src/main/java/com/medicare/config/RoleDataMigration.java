package com.medicare.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RoleDataMigration implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public RoleDataMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        jdbcTemplate.update("UPDATE users SET role = CONCAT('ROLE_', role) WHERE role IN ('CUSTOMER', 'ADMIN', 'PHARMACIST')");
    }
}
