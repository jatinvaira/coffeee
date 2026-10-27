package com.coffeee.listener;

import com.coffeee.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        if (!"true".equalsIgnoreCase(System.getenv("SKIP_FLYWAY"))) {
            try {
                DatabaseConfig.runMigrations();
                log.info("Flyway database migrations verified.");
            } catch (Exception e) {
                log.error("Flyway migration warning: {}", e.getMessage());
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DatabaseConfig.shutdown();
    }
}
