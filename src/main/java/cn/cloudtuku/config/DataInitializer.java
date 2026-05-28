package cn.cloudtuku.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Insert a test user on startup so preference insert doesn't fail on FK constraint.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        // Insert test user if not exists
        int count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM t_user WHERE id = 1", Integer.class);
        if (count == 0) {
            jdbcTemplate.update(
                    "INSERT INTO t_user (id, phone, nickname, created_at, updated_at) " +
                    "VALUES (1, '13800138000', 'TestUser', now(), now())");
        }
    }
}
