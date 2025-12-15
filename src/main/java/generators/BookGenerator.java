package generators;

import entities.Book;
import enums.BookStatus;
import enums.Genre;
import records.Address;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class BookGenerator {
    private static final String[] TITLES = {
            "Тайный сад", "Цифровая крепость", "Эхо времени", "Тихие шёпоты",
            "За горизонтом", "Багровая тень", "Квантовые сны", "Древние тайны",
            "Несовершенное будущее", "Потерянная цивилизация", "Вечное пламя", "Полночное солнце",
            "Глубины океана", "Горная вершина", "Пустынные ветры", "Городские легенды"
    };

    private static final String[] ADJECTIVES = {
            "Великий", "Тайный", "Потерянный", "Скрытый", "Древний",
            "Современный", "Цифровой", "Квантовый", "Загадочный", "Волшебный"
    };

    private static final String[] NOUNS = {
            "Путешествие", "Открытие", "Секрет", "Код", "Мир",
            "Мечта", "Легенда", "Тайна", "История", "Приключение"
    };

    private static final String[] LANGUAGES = {
            "Русский", "Английский", "Испанский", "Французский", "Немецкий", "Итальянский"
    };

    private static final String[][] KEYWORDS = {
            {"программирование", "технологии"}, {"фантастика", "история"},
            {"наука", "исследования"}, {"история", "прошлое"},
            {"искусство", "творчество"}, {"бизнес", "деньги"}
    };

    private final Set<Long> generatedIsbns = new HashSet<>();
    private final Random random = new Random();
    private final List<Integer> authorIds;
    private final List<Integer> publisherIds;
    private final List<Address> publisherAddresses;

    // Веса для жанров (некоторые жанры популярнее)
    private static final Map<Genre, Integer> GENRE_WEIGHTS = Map.ofEntries(
            Map.entry(Genre.FICTION, 25),           // Самый популярный
            Map.entry(Genre.FANTASY, 20),           // Очень популярный
            Map.entry(Genre.MYSTERY, 15),
            Map.entry(Genre.THRILLER, 12),
            Map.entry(Genre.ROMANCE, 10),
            Map.entry(Genre.SCIENCE, 8),
            Map.entry(Genre.NON_FICTION, 5),
            Map.entry(Genre.BIOGRAPHY, 3),
            Map.entry(Genre.HISTORY, 2),
            Map.entry(Genre.CHILDREN, 15),
            Map.entry(Genre.HORROR, 8),
            Map.entry(Genre.ADVENTURE, 10),
            Map.entry(Genre.POETRY, 1),             // Редкий
            Map.entry(Genre.DRAMA, 4),
            Map.entry(Genre.COMPUTER_SCIENCE, 7)
    );

    // Веса для статусов (большинство книг доступно)
    private static final Map<BookStatus, Integer> STATUS_WEIGHTS = Map.of(
            BookStatus.AVAILABLE, 60,       // 60% доступно
            BookStatus.BORROWED, 25,        // 25% выдано
            BookStatus.RESERVED, 10,        // 10% забронировано
            BookStatus.UNDER_REPAIR, 3,     // 3% на реставрации
            BookStatus.LOST, 2              // 2% потеряно
    );

    public BookGenerator(List<Integer> authorIds, List<Integer> publisherIds,
                         List<Address> publisherAddresses) {
        this.authorIds = new ArrayList<>(authorIds);
        this.publisherIds = new ArrayList<>(publisherIds);
        this.publisherAddresses = new ArrayList<>(publisherAddresses);
    }

    public List<Book> generateBooks(int count) {
        List<Book> books = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            books.add(generateBook());
        }
        return books;
    }

    public List<Book> generateBooksOptimized(int count) {
        List<Book> books = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            books.add(generateRealisticBook(i));
        }
        return books;
    }

    /**
     * Генерация реалистичной книги с неравномерным распределением
     */
    private Book generateRealisticBook(int index) {
        long isbn = 9780000000000L + index;
        String title = generateTitle();

        // Неравномерное распределение по годам (больше современных книг)
        int year = generateRealisticYear();
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28);
        LocalDate publicationDate = LocalDate.of(year, month, day);

        // Жанр с учетом весов
        Genre genre = getWeightedGenre();

        int publisherIndex = index % publisherIds.size();
        Address publisherAddress = publisherAddresses.get(publisherIndex);
        List<String> keywords = Arrays.asList(KEYWORDS[random.nextInt(KEYWORDS.length)]);

        int authorId = authorIds.get(index % authorIds.size());
        int publisherId = publisherIds.get(publisherIndex);

        // Статус с учетом весов
        BookStatus status = getWeightedStatus();

        // Цена зависит от жанра и года
        double price = generateRealisticPrice(genre, year);

        // Количество страниц зависит от жанра
        int pageCount = generateRealisticPageCount(genre);

        String language = LANGUAGES[random.nextInt(LANGUAGES.length)];

        // Бестселлеры редки (5%)
        boolean isBestSeller = random.nextDouble() < 0.05;

        return new Book(isbn, title, publicationDate, genre, publisherAddress, keywords,
                authorId, publisherId, status, price, pageCount, language, isBestSeller);
    }

    /**
     * Генерация года с акцентом на современные книги
     */
    private int generateRealisticYear() {
        double rand = random.nextDouble();

        if (rand < 0.50) {
            // 50% - последние 10 лет (2014-2024)
            return 2014 + random.nextInt(11);
        } else if (rand < 0.75) {
            // 25% - 2000-2013
            return 2000 + random.nextInt(14);
        } else if (rand < 0.90) {
            // 15% - 1980-1999
            return 1980 + random.nextInt(20);
        } else {
            // 10% - 1950-1979
            return 1950 + random.nextInt(30);
        }
    }

    /**
     * Выбор жанра с учетом весов
     */
    private Genre getWeightedGenre() {
        int totalWeight = GENRE_WEIGHTS.values().stream().mapToInt(Integer::intValue).sum();
        int randomWeight = random.nextInt(totalWeight);

        int currentWeight = 0;
        for (Map.Entry<Genre, Integer> entry : GENRE_WEIGHTS.entrySet()) {
            currentWeight += entry.getValue();
            if (randomWeight < currentWeight) {
                return entry.getKey();
            }
        }

        return Genre.FICTION; // Fallback
    }

    /**
     * Выбор статуса с учетом весов
     */
    private BookStatus getWeightedStatus() {
        int totalWeight = STATUS_WEIGHTS.values().stream().mapToInt(Integer::intValue).sum();
        int randomWeight = random.nextInt(totalWeight);

        int currentWeight = 0;
        for (Map.Entry<BookStatus, Integer> entry : STATUS_WEIGHTS.entrySet()) {
            currentWeight += entry.getValue();
            if (randomWeight < currentWeight) {
                return entry.getKey();
            }
        }

        return BookStatus.AVAILABLE; // Fallback
    }

    /**
     * Реалистичная цена в зависимости от жанра и года
     */
    private double generateRealisticPrice(Genre genre, int year) {
        double basePrice;

        // Базовая цена по жанру
        switch (genre) {
            case COMPUTER_SCIENCE, SCIENCE -> basePrice = 40 + random.nextDouble() * 60;
            case NON_FICTION, BIOGRAPHY, HISTORY -> basePrice = 25 + random.nextDouble() * 35;
            case FICTION, FANTASY, THRILLER, MYSTERY -> basePrice = 15 + random.nextDouble() * 25;
            case CHILDREN, POETRY -> basePrice = 10 + random.nextDouble() * 15;
            default -> basePrice = 12 + random.nextDouble() * 20;
        }

        // Современные книги дороже
        if (year >= 2020) {
            basePrice *= 1.3;
        } else if (year >= 2015) {
            basePrice *= 1.1;
        } else if (year < 1990) {
            basePrice *= 0.7; // Старые книги дешевле
        }

        return Math.round(basePrice * 100.0) / 100.0;
    }

    /**
     * Реалистичное количество страниц по жанру
     */
    private int generateRealisticPageCount(Genre genre) {
        return switch (genre) {
            case COMPUTER_SCIENCE, SCIENCE, NON_FICTION -> 300 + random.nextInt(500);
            case FICTION, FANTASY, THRILLER, MYSTERY -> 250 + random.nextInt(400);
            case BIOGRAPHY, HISTORY -> 200 + random.nextInt(400);
            case CHILDREN -> 50 + random.nextInt(150);
            case POETRY -> 80 + random.nextInt(120);
            default -> 150 + random.nextInt(350);
        };
    }

    private Book generateBook() {
        long isbn = generateUniqueIsbn();
        String title = generateTitle();
        LocalDate publicationDate = generateRandomDate(1950, 2024);
        Genre genre = Genre.values()[random.nextInt(Genre.values().length)];

        int publisherIndex = random.nextInt(publisherIds.size());
        Address publisherAddress = publisherAddresses.get(publisherIndex);
        List<String> keywords = Arrays.asList(KEYWORDS[random.nextInt(KEYWORDS.length)]);

        int authorId = authorIds.get(random.nextInt(authorIds.size()));
        int publisherId = publisherIds.get(publisherIndex);
        BookStatus status = BookStatus.values()[random.nextInt(BookStatus.values().length)];
        double price = 5 + random.nextDouble() * 95;
        int pageCount = 100 + random.nextInt(900);
        String language = LANGUAGES[random.nextInt(LANGUAGES.length)];
        boolean isBestSeller = random.nextDouble() < 0.1;

        return new Book(isbn, title, publicationDate, genre, publisherAddress, keywords,
                authorId, publisherId, status, price, pageCount, language, isBestSeller);
    }

    private String generateTitle() {
        if (random.nextDouble() < 0.7) {
            return ADJECTIVES[random.nextInt(ADJECTIVES.length)] + " " +
                    NOUNS[random.nextInt(NOUNS.length)];
        } else {
            return TITLES[random.nextInt(TITLES.length)];
        }
    }

    private long generateUniqueIsbn() {
        long isbn;
        int attempts = 0;
        do {
            isbn = 9780000000000L + random.nextInt(1000000000);
            attempts++;
            if (attempts > 100) {
                isbn = 9780000000000L + System.nanoTime() % 1000000000;
                break;
            }
        } while (generatedIsbns.contains(isbn));
        generatedIsbns.add(isbn);
        return isbn;
    }

    private LocalDate generateRandomDate(int startYear, int endYear) {
        long minDay = LocalDate.of(startYear, 1, 1).toEpochDay();
        long maxDay = LocalDate.of(endYear, 12, 31).toEpochDay();
        long randomDay = ThreadLocalRandom.current().nextLong(minDay, maxDay);
        return LocalDate.ofEpochDay(randomDay);
    }
}
