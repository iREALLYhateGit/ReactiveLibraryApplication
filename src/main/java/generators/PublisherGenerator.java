package generators;

import entities.Publisher;
import records.Address;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class PublisherGenerator {
    private static final String[] PUBLISHER_NAMES = {
            "Эксмо", "АСТ", "Дрофа", "Просвещение", "Росмэн",
            "Азбука", "Вече", "Олма-Пресс", "Амфора", "Центрполиграф"
    };

    private static final String[] CITIES = {
            "Москва", "Санкт-Петербург", "Новосибирск",
            "Екатеринбург", "Казань", "Нижний Новгород"
    };

    private static final String[] STREETS = {
            "ул. Ленина", "пр. Мира", "ул. Пушкина",
            "ул. Гагарина", "ул. Советская", "ул. Центральная"
    };

    private static final String[][] SPECIALTIES = {
            {"Художественная литература", "Нон-фикшн"},
            {"Академическая", "Учебники"},
            {"Детская", "Образование"},
            {"Наука", "Технологии"},
            {"Искусство", "Фотография"},
            {"Бизнес", "Экономика"}
    };

    public List<Publisher> generatePublishers(int count) {
        List<Publisher> publishers = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            publishers.add(generatePublisher());
        }
        return publishers;
    }

    public List<Publisher> generatePublishersOptimized(int count) {
        List<Publisher> publishers = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            publishers.add(generatePublisherOptimized(i));
        }
        return publishers;
    }

    private Publisher generatePublisher() {
        int publisherId = generateUniqueId();
        String name = PUBLISHER_NAMES[random.nextInt(PUBLISHER_NAMES.length)] + " " + (random.nextInt(50) + 1);
        Address address = generateAddress();
        LocalDate foundationDate = generateRandomDate(1800, 2020);
        List<String> specialties = Arrays.asList(SPECIALTIES[random.nextInt(SPECIALTIES.length)]);
        int publishedBooksCount = 100 + random.nextInt(9900);

        return new Publisher(publisherId, name, address, foundationDate, specialties, publishedBooksCount);
    }

    private Publisher generatePublisherOptimized(int index) {
        int publisherId = 100 + index;
        String name = PUBLISHER_NAMES[index % PUBLISHER_NAMES.length] + " " + (index + 1);

        Address address = new Address(
                (index + 1) + " " + STREETS[index % STREETS.length],
                CITIES[index % CITIES.length],
                String.format("%05d", index)
        );

        int year = 1800 + (index % 220);
        LocalDate foundationDate = LocalDate.of(year, 1, 1);
        List<String> specialties = Arrays.asList(SPECIALTIES[index % SPECIALTIES.length]);
        int publishedBooksCount = 100 + (index * 10);

        return new Publisher(publisherId, name, address, foundationDate, specialties, publishedBooksCount);
    }

    private Address generateAddress() {
        String street = random.nextInt(1000) + " " + STREETS[random.nextInt(STREETS.length)];
        String city = CITIES[random.nextInt(CITIES.length)];
        String postalCode = String.format("%05d", random.nextInt(100000));
        return new Address(street, city, postalCode);
    }

    private final Random random = new Random();
    private final Set<Integer> generatedIds = new HashSet<>();

    private int generateUniqueId() {
        int id;
        do {
            id = 100 + random.nextInt(900);
        } while (generatedIds.contains(id));
        generatedIds.add(id);
        return id;
    }

    private LocalDate generateRandomDate(int startYear, int endYear) {
        long minDay = LocalDate.of(startYear, 1, 1).toEpochDay();
        long maxDay = LocalDate.of(endYear, 12, 31).toEpochDay();
        long randomDay = ThreadLocalRandom.current().nextLong(minDay, maxDay);
        return LocalDate.ofEpochDay(randomDay);
    }
}