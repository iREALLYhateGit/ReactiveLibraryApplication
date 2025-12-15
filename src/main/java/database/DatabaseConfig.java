package database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find application.properties");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    public static String getUrl() {
        return properties.getProperty("db.url", "r2dbc:postgresql://localhost:2004/library_db");
    }

    public static String getUsername() {
        return properties.getProperty("db.username", "postgres");
    }

    public static String getPassword() {
        return properties.getProperty("db.password", "dragons&ladders2004");
    }

    public static int getMaxPoolSize() {
        return Integer.parseInt(properties.getProperty("db.pool.maxSize", "10"));
    }

    public static int getMinIdle() {
        return Integer.parseInt(properties.getProperty("db.pool.minIdle", "2"));
    }
}
