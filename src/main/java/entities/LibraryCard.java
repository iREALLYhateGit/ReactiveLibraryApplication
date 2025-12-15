package entities;

import java.time.LocalDate;

public class LibraryCard {
    private final String cardNumber;
    private final int readerId;
    private final LocalDate issueDate;
    private final LocalDate expirationDate;
    private final String cardType;
    private final int maxBooksAllowed;
    private final boolean isActive;

    public LibraryCard(String cardNumber, int readerId, LocalDate issueDate,
                       LocalDate expirationDate, String cardType, int maxBooksAllowed, boolean isActive) {
        this.cardNumber = cardNumber;
        this.readerId = readerId;
        this.issueDate = issueDate;
        this.expirationDate = expirationDate;
        this.cardType = cardType;
        this.maxBooksAllowed = maxBooksAllowed;
        this.isActive = isActive;
    }

    public String getCardNumber() { return cardNumber; }
    public int getReaderId() { return readerId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public String getCardType() { return cardType; }
    public int getMaxBooksAllowed() { return maxBooksAllowed; }
    public boolean isActive() { return isActive; }

    @Override
    public String toString() {
        return String.format("LibraryCard[Number=%s, ReaderID=%d, Issue=%s, Expire=%s, Type=%s, MaxBooks=%d, Active=%s]",
                cardNumber, readerId, issueDate, expirationDate, cardType, maxBooksAllowed, isActive);
    }
}