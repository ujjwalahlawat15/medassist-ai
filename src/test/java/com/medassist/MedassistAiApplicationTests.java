package com.medassist;

import java.util.List;

import com.medassist.support.IntegrationTest;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Boots the full application against a real PostgreSQL (Testcontainers) and checks that Flyway
 * migrated the schema.
 */
@IntegrationTest
class MedassistAiApplicationTests {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    void flywayAppliedBaselineMigrationSuccessfully() {
        List<String> applied = jdbcTemplate.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank", String.class);
        assertThat(applied).contains("1");

        Integer failed = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE NOT success", Integer.class);
        assertThat(failed).isZero();
    }

    @Test
    void baselineExtensionsAreInstalled() {
        List<String> extensions = jdbcTemplate.queryForList("SELECT extname FROM pg_extension", String.class);
        assertThat(extensions).contains("pg_trgm", "citext");
    }

    @Test
    void databaseSessionUsesUtc() {
        String timeZone = jdbcTemplate.queryForObject("SHOW TIME ZONE", String.class);
        assertThat(timeZone).isIn("UTC", "Etc/UTC");
    }
}
