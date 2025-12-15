package database.repositories;

import database.DBConnectionPool;
import entities.Reader;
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

public class ReaderRepository {


//    ON CONFLICT (reader_id) DO NOTHING
//                              RETURNING reader_id
    public Single<Integer> insertReader(Reader reader) {
        Mono<Integer> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("""
                          INSERT INTO readers (reader_id, first_name, last_name, birth_date,
                              street, city, postal_code, email, phone_number,
                              registration_date, preferences)
                          VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11)
                          ON CONFLICT DO NOTHING
                          RETURNING reader_id
                          """)
                                .bind("$1", reader.getReaderId())
                                .bind("$2", reader.getFirstName())
                                .bind("$3", reader.getLastName())
                                .bind("$4", reader.getBirthDate())
                                .bind("$5", reader.getAddress().street())
                                .bind("$6", reader.getAddress().city())
                                .bind("$7", reader.getAddress().postalCode())
                                .bind("$8", reader.getEmail())
                                .bind("$9", reader.getPhoneNumber())
                                .bind("$10", reader.getRegistrationDate())
                                .bind("$11", reader.getPreferences().toArray(new String[0]))
                                .execute())
                        .flatMap(result -> Mono.from(result.map((row, meta) -> row.get("reader_id", Integer.class))))
                        .defaultIfEmpty(reader.getReaderId()),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    public Observable<Integer> insertReadersStream(List<Reader> readers) {
        return Observable.fromIterable(readers)
                .flatMap(reader -> insertReader(reader).toObservable(), false, 5)
                .subscribeOn(Schedulers.io());
    }

    public Observable<Reader> getAllReaders() {
        Flux<Reader> flux = Flux.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Flux.from(conn.createStatement("SELECT * FROM readers ORDER BY reader_id").execute())
                        .flatMap(result -> Flux.from(result.map((row, meta) -> mapRowToReader(row)))),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.fluxToObservable(flux).subscribeOn(Schedulers.io());
    }

    public Single<Long> countReaders() {
        Mono<Long> mono = Mono.usingWhen(
                DBConnectionPool.getConnection(),
                conn -> Mono.from(conn.createStatement("SELECT COUNT(*) AS cnt FROM readers").execute())
                        .flatMap(result -> Mono.from(result.map((row, meta) -> row.get("cnt", Long.class)))),
                conn -> Mono.from(conn.close())
        );
        return RxJava3Adapter.monoToSingle(mono).subscribeOn(Schedulers.io());
    }

    private Reader mapRowToReader(Row row) {
        String[] prefsArray = row.get("preferences", String[].class);
        List<String> preferences = prefsArray != null ? Arrays.asList(prefsArray) : new ArrayList<>();

        Address address = new Address(
                row.get("street", String.class),
                row.get("city", String.class),
                row.get("postal_code", String.class)
        );

        return new Reader(
                row.get("reader_id", Integer.class),
                row.get("first_name", String.class),
                row.get("last_name", String.class),
                row.get("birth_date", java.time.LocalDate.class),
                address,
                row.get("email", String.class),
                row.get("phone_number", String.class),
                row.get("registration_date", java.time.LocalDate.class),
                preferences,
                0
        );
    }
}
