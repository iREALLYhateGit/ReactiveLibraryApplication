package generators;

import entities.LibraryCard;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class LibraryCardGenerator {
    private static final String[] CARD_TYPES = {"Standard", "Premium", "Student", "Senior", "Corporate"};

    private final Set<String> generatedCardNumbers = new HashSet<>();
    private final Random random = new Random();
    private final List<Integer> readerIds;

    public LibraryCardGenerator(List<Integer> readerIds) {
        this.readerIds = new ArrayList<>(readerIds);
    }

    public List<LibraryCard> generateLibraryCards(int count) {
        List<LibraryCard> cards = new ArrayList<>();
        Collections.shuffle(readerIds);

        for (int i = 0; i < Math.min(count, readerIds.size()); i++) {
            cards.add(generateLibraryCard(readerIds.get(i)));
        }
        return cards;
    }

    private LibraryCard generateLibraryCard(int readerId) {
        String cardNumber = generateUniqueCardNumber();
        LocalDate issueDate = generateRandomDate(2018, 2024);
        LocalDate expirationDate = issueDate.plusYears(2 + random.nextInt(3));
        String cardType = CARD_TYPES[random.nextInt(CARD_TYPES.length)];
        int maxBooksAllowed = getMaxBooksByType(cardType);
        boolean isActive = random.nextDouble() > 0.1;

        return new LibraryCard(cardNumber, readerId, issueDate, expirationDate,
                cardType, maxBooksAllowed, isActive);
    }

    private String generateUniqueCardNumber() {
        String cardNumber;
        do {
            cardNumber = "CARD" + String.format("%08d", random.nextInt(100000000));
        } while (generatedCardNumbers.contains(cardNumber));
        generatedCardNumbers.add(cardNumber);
        return cardNumber;
    }

    private int getMaxBooksByType(String cardType) {
        return switch (cardType) {
            case "Standard" -> 5;
            case "Premium" -> 20;
            case "Student" -> 10;
            case "Senior" -> 8;
            case "Corporate" -> 15;
            default -> 5;
        };
    }

    private LocalDate generateRandomDate(int startYear, int endYear) {
        long minDay = LocalDate.of(startYear, 1, 1).toEpochDay();
        long maxDay = LocalDate.of(endYear, 12, 31).toEpochDay();
        long randomDay = ThreadLocalRandom.current().nextLong(minDay, maxDay);
        return LocalDate.ofEpochDay(randomDay);
    }
}