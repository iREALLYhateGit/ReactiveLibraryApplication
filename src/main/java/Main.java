import database.DBConnectionPool;
import io.r2dbc.spi.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ui.MainWindow;

import javax.swing.*;
import java.util.List;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            // Инициализируем базу данных
            initializeDatabase();

            // Запускаем UI
            SwingUtilities.invokeLater(() -> {
                try {
                    // Устанавливаем системный Look and Feel
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    logger.warn("Failed to set system look and feel", e);
                }

                MainWindow window = new MainWindow();
                window.setVisible(true);

                logger.info("Application started successfully");
            });

            // Добавляем shutdown hook для корректного закрытия
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Shutting down application...");
                DBConnectionPool.close();
                logger.info("Application shut down successfully");
            }));

        } catch (Exception e) {
            logger.error("Failed to start application", e);
            JOptionPane.showMessageDialog(null,
                    "Ошибка запуска приложения:\n" + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static void initializeDatabase()
    {
        logger.info("Initializing database...");

        Mono.usingWhen(DBConnectionPool.getConnection(),
                Main::runSchemaStatements,
                conn -> Mono.from(conn.close())).block();

        logger.info("Database initialized successfully");
    }

    private static Mono<Void> runSchemaStatements(Connection conn) {
        List<String> ddl = List.of(
                """
                DO $$ BEGIN
                    CREATE TYPE genre_type AS ENUM (
                        'FICTION', 'NON_FICTION', 'SCIENCE', 'FANTASY', 
                        'MYSTERY', 'BIOGRAPHY', 'HISTORY', 'CHILDREN', 
                        'ROMANCE', 'THRILLER', 'HORROR', 'ADVENTURE', 
                        'POETRY', 'DRAMA', 'COMPUTER_SCIENCE'
                    );
                EXCEPTION
                    WHEN duplicate_object THEN null;
                END $$;
                """,
                """
                DO $$ BEGIN
                    CREATE TYPE book_status_type AS ENUM (
                        'AVAILABLE', 'BORROWED', 'RESERVED', 'UNDER_REPAIR', 'LOST'
                    );
                EXCEPTION
                    WHEN duplicate_object THEN null;
                END $$;
                """,
                """
                CREATE TABLE IF NOT EXISTS authors (
                    author_id INTEGER PRIMARY KEY,
                    first_name VARCHAR(100) NOT NULL,
                    last_name VARCHAR(100) NOT NULL,
                    birth_date DATE NOT NULL,
                    nationality VARCHAR(100),
                    is_alive BOOLEAN DEFAULT true
                )
            """,
                """
                CREATE TABLE IF NOT EXISTS publishers (
                    publisher_id INTEGER PRIMARY KEY,
                    name VARCHAR(200) NOT NULL,
                    street VARCHAR(200),
                    city VARCHAR(100),
                    postal_code VARCHAR(20),
                    foundation_date DATE,
                    published_books_count INTEGER DEFAULT 0
                )
            """,
                """
                CREATE TABLE IF NOT EXISTS books (
                    isbn BIGINT PRIMARY KEY,
                    title VARCHAR(500) NOT NULL,
                    publication_date DATE NOT NULL,
                    genre genre_type NOT NULL,
                    publisher_street VARCHAR(200),
                    publisher_city VARCHAR(100),
                    publisher_postal_code VARCHAR(20),
                    keywords TEXT[],
                    author_id INTEGER,
                    publisher_id INTEGER,
                    status book_status_type NOT NULL DEFAULT 'AVAILABLE',
                    price DECIMAL(10,2) NOT NULL,
                    page_count INTEGER NOT NULL,
                    language VARCHAR(50) NOT NULL,
                    is_best_seller BOOLEAN DEFAULT false,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """,
                """
                CREATE TABLE IF NOT EXISTS readers (
                    reader_id INTEGER PRIMARY KEY,
                    first_name VARCHAR(100) NOT NULL,
                    last_name VARCHAR(100) NOT NULL,
                    birth_date DATE NOT NULL,
                    street VARCHAR(200),
                    city VARCHAR(100),
                    postal_code VARCHAR(20),
                    email VARCHAR(200) UNIQUE,
                    phone_number VARCHAR(50),
                    registration_date DATE NOT NULL,
                    preferences TEXT[]
                )
            """,
                "CREATE INDEX IF NOT EXISTS idx_books_genre ON books(genre)",
           "CREATE INDEX IF NOT EXISTS idx_books_status ON books(status)",
            "CREATE INDEX IF NOT EXISTS idx_books_author ON books(author_id)",
            "CREATE INDEX IF NOT EXISTS idx_books_title ON books(title)"
        );

        return Flux.fromIterable(ddl).concatMap(sql -> Mono.from(conn.createStatement(sql).execute()).then()).then();
    }
}
