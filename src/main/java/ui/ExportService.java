package util;

import entities.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Сервис для экспорта данных в различные форматы
 */
public class ExportService {
    private static final Logger logger = LoggerFactory.getLogger(ExportService.class);
    private static final DateTimeFormatter FILE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    /**
     * Экспорт книг в CSV
     */
    public static File exportBooksToCSV(List<Book> books, String filename) throws IOException {
        if (filename == null || filename.isEmpty()) {
            filename = "books_export_" + LocalDateTime.now().format(FILE_TIME_FORMATTER) + ".csv";
        }

        File file = new File(filename);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // Заголовок CSV
            writer.write("ISBN,Title,Publication Date,Genre,Author ID,Publisher ID,Status,Price,Pages,Language,Best Seller\n");

            // Данные
            for (Book book : books) {
                writer.write(String.format("%d,\"%s\",%s,%s,%d,%d,%s,%.2f,%d,%s,%b\n",
                        book.getIsbn(),
                        escapeCSV(book.getTitle()),
                        book.getPublicationDate(),
                        book.getGenre(),
                        book.getAuthorId(),
                        book.getPublisherId(),
                        book.getStatus(),
                        book.getPrice(),
                        book.getPageCount(),
                        book.getLanguage(),
                        book.isBestSeller()
                ));
            }
        }

        logger.info("Exported {} books to CSV: {}", books.size(), file.getAbsolutePath());
        return file;
    }

    /**
     * Экспорт книг в JSON
     */
    public static File exportBooksToJSON(List<Book> books, String filename) throws IOException {
        if (filename == null || filename.isEmpty()) {
            filename = "books_export_" + LocalDateTime.now().format(FILE_TIME_FORMATTER) + ".json";
        }

        File file = new File(filename);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("{\n");
            writer.write("  \"exportDate\": \"" + LocalDateTime.now() + "\",\n");
            writer.write("  \"totalBooks\": " + books.size() + ",\n");
            writer.write("  \"books\": [\n");

            for (int i = 0; i < books.size(); i++) {
                Book book = books.get(i);
                writer.write("    {\n");
                writer.write("      \"isbn\": " + book.getIsbn() + ",\n");
                writer.write("      \"title\": \"" + escapeJSON(book.getTitle()) + "\",\n");
                writer.write("      \"publicationDate\": \"" + book.getPublicationDate() + "\",\n");
                writer.write("      \"genre\": \"" + book.getGenre() + "\",\n");
                writer.write("      \"authorId\": " + book.getAuthorId() + ",\n");
                writer.write("      \"publisherId\": " + book.getPublisherId() + ",\n");
                writer.write("      \"status\": \"" + book.getStatus() + "\",\n");
                writer.write("      \"price\": " + book.getPrice() + ",\n");
                writer.write("      \"pageCount\": " + book.getPageCount() + ",\n");
                writer.write("      \"language\": \"" + book.getLanguage() + "\",\n");
                writer.write("      \"isBestSeller\": " + book.isBestSeller() + "\n");
                writer.write("    }" + (i < books.size() - 1 ? "," : "") + "\n");
            }

            writer.write("  ]\n");
            writer.write("}\n");
        }

        logger.info("Exported {} books to JSON: {}", books.size(), file.getAbsolutePath());
        return file;
    }

    /**
     * Экспорт книг в текстовый формат
     */
    public static File exportBooksToText(List<Book> books, String filename) throws IOException {
        if (filename == null || filename.isEmpty()) {
            filename = "books_export_" + LocalDateTime.now().format(FILE_TIME_FORMATTER) + ".txt";
        }

        File file = new File(filename);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("=" .repeat(80) + "\n");
            writer.write("ЭКСПОРТ КНИГ\n");
            writer.write("Дата: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) + "\n");
            writer.write("Всего книг: " + books.size() + "\n");
            writer.write("=".repeat(80) + "\n\n");

            for (int i = 0; i < books.size(); i++) {
                Book book = books.get(i);
                writer.write(String.format("Книга #%d\n", i + 1));
                writer.write(String.format("  ISBN: %d\n", book.getIsbn()));
                writer.write(String.format("  Название: %s\n", book.getTitle()));
                writer.write(String.format("  Дата публикации: %s\n", book.getPublicationDate()));
                writer.write(String.format("  Жанр: %s\n", book.getGenre()));
                writer.write(String.format("  ID автора: %d\n", book.getAuthorId()));
                writer.write(String.format("  Статус: %s\n", book.getStatus()));
                writer.write(String.format("  Цена: %.2f\n", book.getPrice()));
                writer.write(String.format("  Страниц: %d\n", book.getPageCount()));
                writer.write(String.format("  Язык: %s\n", book.getLanguage()));
                writer.write(String.format("  Бестселлер: %s\n", book.isBestSeller() ? "Да" : "Нет"));
                writer.write("-".repeat(80) + "\n");
            }
        }

        logger.info("Exported {} books to TXT: {}", books.size(), file.getAbsolutePath());
        return file;
    }

    /**
     * Экранирование спецсимволов для CSV
     */
    private static String escapeCSV(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }

    /**
     * Экранирование спецсимволов для JSON
     */
    private static String escapeJSON(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
