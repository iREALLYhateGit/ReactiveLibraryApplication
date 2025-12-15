package database.repositories;

import database.DBConnectionPool;
import entities.Book;
import enums.BookStatus;
import enums.Genre;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.r2dbc.spi.Row;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import records.Address;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BookRepository {

    public Single<Long> insertBook(Book book) {
        Mono<Long> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("""
                          INSERT INTO books (isbn, title, publication_date, genre,
                              publisher_street, publisher_city, publisher_postal_code,
                              keywords, author_id, publisher_id, status, price,
                              page_count, language, is_best_seller)
                          VALUES ($1, $2, $3, $4::genre_type, $5, $6, $7, $8, $9, $10,
                                  $11::book_status_type, $12, $13, $14, $15)
                          ON CONFLICT (isbn) DO NOTHING
                          RETURNING isbn
                          """)
                                .bind("$1", book.getIsbn())
                                .bind("$2", book.getTitle())
                                .bind("$3", book.getPublicationDate())
                                .bind("$4", book.getGenre().name())
                                .bind("$5", book.getPublisherAddress().street())
                                .bind("$6", book.getPublisherAddress().city())
                                .bind("$7", book.getPublisherAddress().postalCode())
                                .bind("$8", book.getKeywords().toArray(new String[0]))
                                .bind("$9", book.getAuthorId())
                                .bind("$10", book.getPublisherId())
                                .bind("$11", book.getStatus().name())
                                .bind("$12", book.getPrice())
                                .bind("$13", book.getPageCount())
                                .bind("$14", book.getLanguage())
                                .bind("$15", book.isBestSeller())
                                .execute())
                        .flatMap(result -> Mono.from(result.map((row, meta) -> row.get("isbn", Long.class))))
                        .defaultIfEmpty(book.getIsbn()),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    public Observable<Long> insertBooksStream(List<Book> books) {
        return Observable.fromIterable(books)
                .flatMap(b -> insertBook(b).toObservable(), false, 5)
                .subscribeOn(Schedulers.io());
    }

    public Observable<Book> getAllBooks() {
        Flux<Book> flux = Flux.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Flux.from(conn.createStatement("SELECT * FROM books ORDER BY isbn").execute())
                        .flatMap(result -> Flux.from(result.map((row, meta) -> mapRowToBook(row)))),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.fluxToObservable(flux).subscribeOn(Schedulers.io());
    }

    public Observable<Book> findBooksByGenre(Genre genre) {
        Flux<Book> flux = Flux.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Flux.from(conn.createStatement("SELECT * FROM books WHERE genre = $1::genre_type")
                                .bind("$1", genre.name())
                                .execute())
                        .flatMap(result -> Flux.from(result.map((row, meta) -> mapRowToBook(row)))),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.fluxToObservable(flux).subscribeOn(Schedulers.io());
    }

    public Observable<Book> findBooksByStatus(BookStatus status) {
        Flux<Book> flux = Flux.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Flux.from(conn.createStatement("SELECT * FROM books WHERE status = $1::book_status_type")
                                .bind("$1", status.name())
                                .execute())
                        .flatMap(result -> Flux.from(result.map((row, meta) -> mapRowToBook(row)))),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.fluxToObservable(flux).subscribeOn(Schedulers.io());
    }

    public Single<Boolean> updateBookStatus(long isbn, BookStatus newStatus) {
        Mono<Boolean> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("UPDATE books SET status = $1::book_status_type WHERE isbn = $2")
                                .bind("$1", newStatus.name())
                                .bind("$2", isbn)
                                .execute())
                        .flatMap(result -> Mono.from(result.getRowsUpdated()))
                        .map(updated -> updated > 0),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    public Single<List<GenreStats>> getGenreStatistics() {
        Mono<List<GenreStats>> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Flux.from(conn.createStatement("""
                                  SELECT genre, COUNT(*) AS count, AVG(price) AS avg_price
                                  FROM books
                                  GROUP BY genre
                                  ORDER BY count DESC
                                  """).execute())
                        .flatMap(result -> Flux.from(result.map((row, meta) -> new GenreStats(
                                Genre.valueOf(row.get("genre", String.class)),
                                row.get("count", Integer.class),
                                row.get("avg_price", Double.class)
                        ))))
                        .collectList(),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    public Single<Long> countBooks() {
        Mono<Long> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("SELECT COUNT(*) AS cnt FROM books").execute())
                        .flatMap(result -> Mono.from(result.map((row, meta) -> row.get("cnt", Long.class)))),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    public Single<Boolean> clearBooks() {
        Mono<Boolean> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("TRUNCATE TABLE books RESTART IDENTITY CASCADE").execute())
                        .flatMap(result -> Mono.from(result.getRowsUpdated()).defaultIfEmpty(0L)).thenReturn(true),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    private Book mapRowToBook(Row row) {
        String[] keywordsArray = row.get("keywords", String[].class);
        List<String> keywords = keywordsArray != null ? Arrays.asList(keywordsArray) : new ArrayList<>();

        Address address = new Address(
                row.get("publisher_street", String.class),
                row.get("publisher_city", String.class),
                row.get("publisher_postal_code", String.class)
        );

        return new Book(
                row.get("isbn", Long.class),
                row.get("title", String.class),
                row.get("publication_date", java.time.LocalDate.class),
                Genre.valueOf(row.get("genre", String.class)),
                address,
                keywords,
                row.get("author_id", Integer.class),
                row.get("publisher_id", Integer.class),
                BookStatus.valueOf(row.get("status", String.class)),
                row.get("price", Double.class),
                row.get("page_count", Integer.class),
                row.get("language", String.class),
                row.get("is_best_seller", Boolean.class)
        );
    }

    public static class GenreStats {
        public final Genre genre;
        public final int count;
        public final double avgPrice;

        public GenreStats(Genre genre, int count, double avgPrice) {
            this.genre = genre;
            this.count = count;
            this.avgPrice = avgPrice;
        }

        @Override
        public String toString() {
            return String.format("%s: %d books, avg price %.2f", genre, count, avgPrice);
        }
    }
}
