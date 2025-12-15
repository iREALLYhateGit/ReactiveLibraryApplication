package database.repositories;

import database.DBConnectionPool;
import entities.Author;
import io.r2dbc.spi.Row;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class AuthorRepository {
    private static final Logger logger = LoggerFactory.getLogger(AuthorRepository.class);

    public Single<Integer> insertAuthor(Author author) {
        Mono<Integer> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("""
                          INSERT INTO authors (author_id, first_name, last_name, birth_date, nationality, is_alive)
                          VALUES ($1, $2, $3, $4, $5, $6)
                          ON CONFLICT (author_id) DO NOTHING
                          RETURNING author_id
                          """)
                                .bind("$1", author.getAuthorId())
                                .bind("$2", author.getFirstName())
                                .bind("$3", author.getLastName())
                                .bind("$4", author.getBirthDate())
                                .bind("$5", author.getNationality())
                                .bind("$6", author.isAlive())
                                .execute())
                        .flatMap(result -> Mono.from(result.map((row, meta) ->
                                row.get("author_id", Integer.class))))
                        .defaultIfEmpty(author.getAuthorId()),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    public Observable<Integer> insertAuthorsStream(List<Author> authors) {
        return Observable.fromIterable(authors)
                .flatMap(a -> insertAuthor(a).toObservable(), false, 5)
                .subscribeOn(Schedulers.io());
    }

    public @NonNull Observable<Author> getAllAuthors() {
        Flux<Author> flux = Flux.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Flux.from(conn.createStatement("SELECT * FROM authors ORDER BY author_id").execute())
                        .flatMap(result -> Flux.from(result.map((row, meta) -> mapRowToAuthor(row)))),
                conn -> Mono.from(conn.close())
        );

        return RxJava3Adapter.fluxToObservable(flux).subscribeOn(Schedulers.io());
    }


    public Single<Long> countAuthors() {
        Mono<Long> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("SELECT COUNT(*) AS cnt FROM authors").execute())
                        .flatMap(result -> Mono.from(result.map((row, meta) -> row.get("cnt", Long.class)))),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    private Author mapRowToAuthor(Row row) {
        return new Author(
                row.get("author_id", Integer.class),
                row.get("first_name", String.class),
                row.get("last_name", String.class),
                row.get("birth_date", java.time.LocalDate.class),
                row.get("nationality", String.class),
                row.get("is_alive", Boolean.class)
        );
    }
}
