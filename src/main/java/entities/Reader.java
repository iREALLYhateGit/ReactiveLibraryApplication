package entities;

import records.Address;

import java.time.LocalDate;
import java.util.List;

public class Reader {
    private final int readerId;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDate;
    private final Address address;
    private final String email;
    private final String phoneNumber;
    private final LocalDate registrationDate;
    private final List<String> preferences;

    public Reader(int readerId, String firstName, String lastName, LocalDate birthDate,
                  Address address, String email, String phoneNumber, LocalDate registrationDate,
                  List<String> preferences, int i) {
        this.readerId = readerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.address = address;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.registrationDate = registrationDate;
        this.preferences = preferences;
    }

    public int getReaderId() { return readerId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getBirthDate() { return birthDate; }
    public Address getAddress() { return address; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public List<String> getPreferences() { return preferences; }

    @Override
    public String toString() {
        return String.format("Reader[ID=%d, Name=%s %s, Born=%s, Email=%s, Registered=%s, Preferences=%s]",
                readerId, firstName, lastName, birthDate, email, registrationDate, preferences);
    }
}