package entities;

import records.Address;

import java.time.LocalDate;
import java.util.List;

public class Publisher {
    private final int publisherId;
    private final String name;
    private final Address address;
    private final LocalDate foundationDate;
    private final List<String> specialties;
    private final int publishedBooksCount;

    public Publisher(int publisherId, String name, Address address, LocalDate foundationDate,
                     List<String> specialties, int publishedBooksCount) {
        this.publisherId = publisherId;
        this.name = name;
        this.address = address;
        this.foundationDate = foundationDate;
        this.specialties = specialties;
        this.publishedBooksCount = publishedBooksCount;
    }

    public int getPublisherId() { return publisherId; }
    public String getName() { return name; }
    public Address getAddress() { return address; }
    public LocalDate getFoundationDate() { return foundationDate; }
    public List<String> getSpecialties() { return specialties; }
    public int getPublishedBooksCount() { return publishedBooksCount; }

    @Override
    public String toString() {
        return String.format("Publisher[ID=%d, Name=%s, Address=%s, Founded=%s, Specialties=%s, Books=%d]",
                publisherId, name, address, foundationDate, specialties, publishedBooksCount);
    }
}