package entities;

import enums.BookStatus;
import enums.Genre;
import records.Address;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Book {
    private final long isbn;
    private final String title;
    private final LocalDate publicationDate;
    private final Genre genre;
    private final Address publisherAddress;
    private final List<String> keywords;
    private final int authorId;
    private final int publisherId;
    private final BookStatus status;
    private final double price;
    private final int pageCount;
    private final String language;
    private final boolean isBestSeller;

    public Book(long isbn, String title, LocalDate publicationDate, Genre genre,
                Address publisherAddress, List<String> keywords, int authorId, int publisherId,
                BookStatus status, double price, int pageCount, String language, boolean isBestSeller) {
        this.isbn = isbn;
        this.title = title;
        this.publicationDate = publicationDate;
        this.genre = genre;
        this.publisherAddress = publisherAddress;
        this.keywords = keywords;
        this.authorId = authorId;
        this.publisherId = publisherId;
        this.status = status;
        this.price = price;
        this.pageCount = pageCount;
        this.language = language;
        this.isBestSeller = isBestSeller;
    }

    // ========== ВСЕ ГЕТТЕРЫ ==========

    public long getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getPublicationDate() {
        return publicationDate;
    }

    public Genre getGenre() {
        return genre;
    }

    public Address getPublisherAddress() {
        return publisherAddress;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public int getAuthorId() {
        return authorId;
    }

    public int getPublisherId() {   // ← ЭТОТ ГЕТТЕР БЫЛ ПРОПУЩЕН
        return publisherId;
    }

    public BookStatus getStatus() {
        return status;
    }

    public double getPrice() {      // ← ЭТОТ ГЕТТЕР БЫЛ ПРОПУЩЕН
        return price;
    }

    public int getPageCount() {
        return pageCount;
    }

    public String getLanguage() {
        return language;
    }

    public boolean isBestSeller() {
        return isBestSeller;
    }

    // ========== ДОПОЛНИТЕЛЬНЫЕ МЕТОДЫ ==========

    /**
     * Метод с задержкой для статуса книги (для демонстрации асинхронности)
     */
    public BookStatus getStatusWithDelay(long delayMillis) {
        if (delayMillis > 0) {
            try {
                TimeUnit.MILLISECONDS.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted during delay", e);
            }
        }
        return status;
    }

    @Override
    public String toString() {
        return String.format(
                "Book[ISBN=%d, Title='%s', Published=%s, Genre=%s, AuthorID=%d, PublisherID=%d, Status=%s, Price=%.2f, Pages=%d]",
                isbn, title, publicationDate, genre, authorId, publisherId, status, price, pageCount
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return isbn == book.isbn;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(isbn);
    }
}
