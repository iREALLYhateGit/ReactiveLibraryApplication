package generators;

import entities.Reader;
import records.Address;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class ReaderGenerator {
    private static final String[] FIRST_NAMES = {"Alice", "Bob", "Charlie", "Diana", "Edward", "Fiona", "George", "Hannah"};
    private static final String[] LAST_NAMES = {"Taylor", "Lee", "Clark", "Walker", "Hall", "Young", "King", "Scott"};
    private static final String[] DOMAINS = {"gmail.com", "yahoo.com", "hotmail.com", "outlook.com"};
    private static final String[] CITIES = {"New York", "London", "Paris", "Berlin", "Tokyo"};
    private static final String[] STREETS = {"Main St", "Oak Ave", "Maple Dr", "Cedar Ln", "Pine St"};
    private static final String[][] PREFERENCES = {{"Fiction", "Mystery"}, {"Science", "Technology"}, {"History", "Biography"}};

    private final Set<Integer> generatedIds = new HashSet<>();
    private final Random random = new Random();

    public List<Reader> generateReaders(int count) {
        List<Reader> readers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            readers.add(generateReader());
        }
        return readers;
    }

    private Reader generateReader() {
        int readerId = generateUniqueId();
        String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
        String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
        LocalDate birthDate = generateRandomDate(1950, 2010);
        Address address = generateAddress();
        String email = generateEmail(firstName, lastName);
        String phoneNumber = generatePhoneNumber();
        LocalDate registrationDate = generateRandomDate(2010, 2024);
        List<String> preferences = Arrays.asList(PREFERENCES[random.nextInt(PREFERENCES.length)]);

        return new Reader(readerId, firstName, lastName, birthDate, address, email,
                phoneNumber, registrationDate, preferences, random.nextInt(100) + 10);
    }

    private Address generateAddress() {
        String street = (random.nextInt(1000) + 1) + " " + STREETS[random.nextInt(STREETS.length)];
        String city = CITIES[random.nextInt(CITIES.length)];
        String postalCode = String.format("%05d", random.nextInt(100000));
        return new Address(street, city, postalCode);
    }

    private String generateEmail(String firstName, String lastName) {
        return firstName.toLowerCase() + "." + lastName.toLowerCase() +
                random.nextInt(100) + "@" + DOMAINS[random.nextInt(DOMAINS.length)];
    }

    private String generatePhoneNumber() {
        return String.format("(%03d) %03d-%04d",
                random.nextInt(900) + 100,
                random.nextInt(900) + 100,
                random.nextInt(10000));
    }

    private int generateUniqueId() {
        int id;
        do {
            id = 10000 + random.nextInt(90000);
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