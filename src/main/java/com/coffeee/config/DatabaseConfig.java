package com.coffeee.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Centralized HikariCP DataSource and Flyway migration configuration.
 */
public final class DatabaseConfig {

    private static volatile DataSource dataSource;

    private DatabaseConfig() {
    }

    public static DataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DatabaseConfig.class) {
                if (dataSource == null) {
                    dataSource = createDefaultDataSource();
                }
            }
        }
        return dataSource;
    }

    /**
     * Runs Flyway schema migrations against the active DataSource.
     */
    public static void runMigrations() {
        Flyway flyway = Flyway.configure()
                .dataSource(getDataSource())
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .baselineVersion("2")
                .load();
        flyway.migrate();
    }

    /**
     * Allows tests to inject an in-memory DataSource (e.g., H2).
     */
    public static synchronized void setDataSource(DataSource customDataSource) {
        if (dataSource instanceof HikariDataSource hikari) {
            hikari.close();
        }
        dataSource = customDataSource;
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    public static synchronized void shutdown() {
        if (dataSource instanceof HikariDataSource hikari) {
            hikari.close();
        }
        dataSource = null;
    }

    private static DataSource createDefaultDataSource() {
        String host = envOrDefault("DB_HOST", "localhost");
        String port = envOrDefault("DB_PORT", "3306");
        String dbName = envOrDefault("DB_NAME", "coffeee");
        String user = envOrDefault("DB_USER", "root");
        String password = envOrDefault("DB_PASSWORD", "");

        String jdbcUrl = String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8",
                host, port, dbName
        );

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(10_000);
        config.setPoolName("CoffeeePool");
        return new HikariDataSource(config);
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }
}
