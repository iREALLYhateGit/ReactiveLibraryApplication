package database;

import io.r2dbc.pool.ConnectionPoolConfiguration;
import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactoryOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import static io.r2dbc.spi.ConnectionFactoryOptions.PASSWORD;
import static io.r2dbc.spi.ConnectionFactoryOptions.USER;

public final class DBConnectionPool
{
    private static final Logger logger = LoggerFactory.getLogger(DBConnectionPool.class);
    private static final io.r2dbc.pool.ConnectionPool pool;

    static {
        try {
            ConnectionFactoryOptions opts = ConnectionFactoryOptions.parse(DatabaseConfig.getUrl())
                    .mutate()
                    .option(USER, DatabaseConfig.getUsername())
                    .option(PASSWORD, DatabaseConfig.getPassword())
                    .build();

            pool = new io.r2dbc.pool.ConnectionPool(
                    ConnectionPoolConfiguration.builder(ConnectionFactories.get(opts))
                            .initialSize(DatabaseConfig.getMinIdle())
                            .maxSize(DatabaseConfig.getMaxPoolSize())
                            .build()
            );

            logger.info("R2DBC connection pool initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize R2DBC connection pool", e);
            throw new RuntimeException("Database connection pool initialization failed", e);
        }
    }

    public static Mono<io.r2dbc.spi.Connection> getConnection() {
        return pool.create();
    }

    public static io.r2dbc.pool.ConnectionPool getPool() {
        return pool;
    }

    public static Mono<Void> close() {
        return pool.disposeLater();
    }
}




//public class ConnectionPool {
//    private static final Logger logger = LoggerFactory.getLogger(ConnectionPool.class);
//    private static HikariDataSource dataSource;
//
//    static {
//        try {
//            HikariConfig config = new HikariConfig();
//            config.setJdbcUrl(DatabaseConfig.getUrl());
//            config.setUsername(DatabaseConfig.getUsername());
//            config.setPassword(DatabaseConfig.getPassword());
//            config.setMaximumPoolSize(DatabaseConfig.getMaxPoolSize());
//            config.setMinimumIdle(DatabaseConfig.getMinIdle());
//            config.setConnectionTimeout(30000);
//            config.setIdleTimeout(600000);
//            config.setMaxLifetime(1800000);
//            config.setAutoCommit(true);
//
//            // PostgreSQL specific settings
//            config.addDataSourceProperty("cachePrepStmts", "true");
//            config.addDataSourceProperty("prepStmtCacheSize", "250");
//            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
//
//            dataSource = new HikariDataSource(config);
//            logger.info("Connection pool initialized successfully");
//        } catch (Exception e) {
//            logger.error("Failed to initialize connection pool", e);
//            throw new RuntimeException("Database connection pool initialization failed", e);
//        }
//    }
//
//    public static Connection getConnection() throws SQLException {
//        return dataSource.getConnection();
//    }
//
//    public static DataSource getDataSource() {
//        return dataSource;
//    }
//
//    public static void close() {
//        if (dataSource != null && !dataSource.isClosed()) {
//            dataSource.close();
//            logger.info("Connection pool closed");
//        }
//    }
//}
