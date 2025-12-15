package service;

import database.repositories.AuthorRepository;
import database.repositories.BookRepository;
import database.repositories.ReaderRepository;
import entities.Author;
import entities.Book;
import entities.Reader;
import enums.BookStatus;
import enums.Genre;
import generators.AuthorGenerator;
import generators.LibraryDataGenerator;
import generators.ReaderGenerator;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.subjects.PublishSubject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class LibraryService {
    private static final Logger logger = LoggerFactory.getLogger(LibraryService.class);

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final ReaderRepository readerRepository;
    private final PublishSubject<LibraryEvent> eventStream;
    private final Random random = new Random();

    public LibraryService() {
        this.bookRepository = new BookRepository();
        this.authorRepository = new AuthorRepository();
        this.readerRepository = new ReaderRepository();
        this.eventStream = PublishSubject.create();
    }

    // ========== ВНУТРЕННИЕ КЛАССЫ ==========

    public static class LibraryEvent {
        public enum Type {
            BOOK_ADDED,
            BOOK_STATUS_CHANGED,
            STATS_UPDATED,
            BOOK_BORROWED,
            BOOK_RETURNED,
            BOOK_RESERVED
        }

        public final Type type;
        public final String message;
        public final Object data;

        public LibraryEvent(Type type, String message, Object data) {
            this.type = type;
            this.message = message;
            this.data = data;
        }
    }

    public static class ProgressUpdate {
        public final int progress;
        public final String message;

        public ProgressUpdate(int progress, String message) {
            this.progress = progress;
            this.message = message;
        }
    }

    public static class BookStatusChange {
        public final long isbn;
        public final String title;
        public final BookStatus oldStatus;
        public final BookStatus newStatus;

        public BookStatusChange(long isbn, String title,
                                BookStatus oldStatus, BookStatus newStatus) {
            this.isbn = isbn;
            this.title = title;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
        }

        @Override
        public String toString() {
            return String.format("ISBN=%d: %s -> %s", isbn, oldStatus, newStatus);
        }
    }

    public static class Statistics {
        public final long bookCount;
        public final long authorCount;
        public final long readerCount;
        public final List<BookRepository.GenreStats> genreStats;

        public Statistics(long bookCount, long authorCount, long readerCount,
                          List<BookRepository.GenreStats> genreStats) {
            this.bookCount = bookCount;
            this.authorCount = authorCount;
            this.readerCount = readerCount;
            this.genreStats = genreStats;
        }
    }

    // ========== ПУБЛИЧНЫЕ МЕТОДЫ ==========

    public Observable<LibraryEvent> getEventStream() {
        return eventStream;
    }

    public Observable<ProgressUpdate> generateAndLoadData(int bookCount) {
        return Observable.create(emitter -> {
            try {
                emitter.onNext(new ProgressUpdate(0, "Начинаем генерацию данных..."));

                LibraryDataGenerator generator = new LibraryDataGenerator();
                int authorCount = Math.max(1, Math.min(bookCount / 50, 1000));

                emitter.onNext(new ProgressUpdate(5, "Генерация авторов..."));
                AuthorGenerator authorGenerator = new AuthorGenerator();
                List<Author> authors = authorGenerator.generateAuthorsOptimized(authorCount);

                emitter.onNext(new ProgressUpdate(10,
                        String.format("Сгенерировано %d авторов", authors.size())));

                emitter.onNext(new ProgressUpdate(15, "Загрузка авторов в БД..."));
                authorRepository.insertAuthorsStream(authors)
                        .blockingSubscribe(
                                id -> {},
                                error -> logger.error("Error inserting authors", error)
                        );

                emitter.onNext(new ProgressUpdate(30, "Авторы загружены"));

                emitter.onNext(new ProgressUpdate(35, "Генерация книг..."));
                List<Book> books = generator.generateBooksOptimized(bookCount);

                emitter.onNext(new ProgressUpdate(50,
                        String.format("Сгенерировано %d книг", books.size())));

                emitter.onNext(new ProgressUpdate(60, "Загрузка книг в БД..."));

                final int[] processed = {0};
                final int totalBooks = books.size();

                bookRepository.insertBooksStream(books)
                        .buffer(100)
                        .blockingSubscribe(
                                batch -> {
                                    processed[0] += batch.size();
                                    int progress = 60 + (int)((processed[0] / (double)totalBooks) * 30);
                                    emitter.onNext(new ProgressUpdate(progress,
                                            String.format("Загружено %d/%d книг", processed[0], totalBooks)));

                                    eventStream.onNext(new LibraryEvent(
                                            LibraryEvent.Type.BOOK_ADDED,
                                            String.format("Добавлено книг: %d", batch.size()),
                                            batch.size()
                                    ));
                                },
                                error -> {
                                    logger.error("Error loading books", error);
                                    emitter.onError(error);
                                },
                                () -> {
                                    emitter.onNext(new ProgressUpdate(95, "Генерация читателей..."));

                                    ReaderGenerator readerGenerator = new ReaderGenerator();
                                    List<Reader> readers = readerGenerator.generateReaders(
                                            Math.min(bookCount / 10, 500));

                                    readerRepository.insertReadersStream(readers)
                                            .blockingSubscribe(
                                                    id -> {},
                                                    error -> logger.error("Error inserting readers", error)
                                            );

                                    emitter.onNext(new ProgressUpdate(100, "Готово!"));
                                    emitter.onComplete();
                                }
                        );

            } catch (Exception e) {
                logger.error("Error in data generation", e);
                emitter.onError(e);
            }
        });
    }

    /**
     * УЛУЧШЕННАЯ симуляция изменения статусов - больше событий и реалистичнее
     */
    public Observable<BookStatusChange> simulateBookStatusChanges() {
        return Observable.interval(500, TimeUnit.MILLISECONDS) // Каждые 0.5 секунды!
                .flatMap(tick -> {
                    // Берем случайное количество книг (от 3 до 10)
                    int booksToChange = 3 + random.nextInt(8);

                    return bookRepository.getAllBooks()
                            .take(100) // Берем из первых 100
                            .toList()
                            .flatMapObservable(books -> {
                                // Случайно выбираем книги
                                List<Book> selectedBooks = new java.util.ArrayList<>();
                                for (int i = 0; i < Math.min(booksToChange, books.size()); i++) {
                                    selectedBooks.add(books.get(random.nextInt(books.size())));
                                }

                                return Observable.fromIterable(selectedBooks);
                            })
                            .flatMapSingle(book -> {
                                // Реалистичные переходы статусов
                                BookStatus newStatus = getRealisticNextStatus(book.getStatus());

                                return bookRepository.updateBookStatus(book.getIsbn(), newStatus)
                                        .map(success -> {
                                            BookStatusChange change = new BookStatusChange(
                                                    book.getIsbn(),
                                                    book.getTitle(),
                                                    book.getStatus(),
                                                    newStatus
                                            );

                                            // Генерируем соответствующее событие
                                            LibraryEvent.Type eventType = switch (newStatus) {
                                                case BORROWED -> LibraryEvent.Type.BOOK_BORROWED;
                                                case AVAILABLE -> LibraryEvent.Type.BOOK_RETURNED;
                                                case RESERVED -> LibraryEvent.Type.BOOK_RESERVED;
                                                default -> LibraryEvent.Type.BOOK_STATUS_CHANGED;
                                            };

                                            eventStream.onNext(new LibraryEvent(
                                                    eventType,
                                                    String.format("📖 '%s': %s → %s",
                                                            truncate(book.getTitle(), 30),
                                                            translateStatus(book.getStatus()),
                                                            translateStatus(newStatus)),
                                                    change
                                            ));

                                            return change;
                                        });
                            });
                });
    }

    /**
     * Реалистичные переходы между статусами
     */
    private BookStatus getRealisticNextStatus(BookStatus currentStatus) {
        return switch (currentStatus) {
            case AVAILABLE -> {
                // Доступная книга может быть: выдана (70%), забронирована (25%), на реставрации (5%)
                double rand = random.nextDouble();
                if (rand < 0.70) yield BookStatus.BORROWED;
                else if (rand < 0.95) yield BookStatus.RESERVED;
                else yield BookStatus.UNDER_REPAIR;
            }
            case BORROWED -> {
                // Выданная книга: возвращается (80%), теряется (5%), остается выданной (15%)
                double rand = random.nextDouble();
                if (rand < 0.80) yield BookStatus.AVAILABLE;
                else if (rand < 0.85) yield BookStatus.LOST;
                else yield BookStatus.BORROWED;
            }
            case RESERVED -> {
                // Зарезервированная: выдается (70%), отменяется (30%)
                yield random.nextDouble() < 0.70 ? BookStatus.BORROWED : BookStatus.AVAILABLE;
            }
            case UNDER_REPAIR -> {
                // На реставрации: возвращается в доступные (90%), остается (10%)
                yield random.nextDouble() < 0.90 ? BookStatus.AVAILABLE : BookStatus.UNDER_REPAIR;
            }
            case LOST -> {
                // Потерянная: находится (10%), остается потерянной (90%)
                yield random.nextDouble() < 0.10 ? BookStatus.AVAILABLE : BookStatus.LOST;
            }
        };
    }

    private String translateStatus(BookStatus status) {
        return switch (status) {
            case AVAILABLE -> "Доступна";
            case BORROWED -> "Выдана";
            case RESERVED -> "Забронирована";
            case UNDER_REPAIR -> "Реставрация";
            case LOST -> "Потеряна";
        };
    }

    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }

    public Observable<Statistics> getRealtimeStatistics() {
        return Observable.interval(1, TimeUnit.SECONDS) // Каждую секунду
                .flatMapSingle(tick -> {
                    return Single.zip(
                            bookRepository.countBooks(),
                            authorRepository.countAuthors(),
                            readerRepository.countReaders(),
                            bookRepository.getGenreStatistics(),
                            (bookCount, authorCount, readerCount, genreStats) -> {
                                Statistics stats = new Statistics(
                                        bookCount, authorCount, readerCount, genreStats);

                                eventStream.onNext(new LibraryEvent(
                                        LibraryEvent.Type.STATS_UPDATED,
                                        "📊 Статистика обновлена",
                                        stats
                                ));

                                return stats;
                            }
                    );
                });
    }

    public Observable<Book> searchBooksAsync(Genre genre, long delayMs) {
        return bookRepository.findBooksByGenre(genre)
                .delay(delayMs, TimeUnit.MILLISECONDS);
    }

    public Observable<Book> getAllBooks() {
        return bookRepository.getAllBooks();
    }

    public Observable<Book> findBooksByStatus(BookStatus status) {
        return bookRepository.findBooksByStatus(status);
    }

    public Single<Statistics> getStatistics() {
        return Single.zip(
                bookRepository.countBooks(),
                authorRepository.countAuthors(),
                readerRepository.countReaders(),
                bookRepository.getGenreStatistics(),
                Statistics::new
        );
    }

    public Single<Boolean> clearAllData() {
        return bookRepository.clearBooks();
    }

}
