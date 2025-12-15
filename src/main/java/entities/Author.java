package entities;

import java.time.LocalDate;

public class Author {
    private final int authorId;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDate;
    private final String nationality;
    private final boolean isAlive;

    public Author(int authorId, String firstName, String lastName, LocalDate birthDate,
                  String nationality, boolean isAlive) {
        this.authorId = authorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.nationality = nationality;
        this.isAlive = isAlive;
    }

    public int getAuthorId() { return authorId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getNationality() { return nationality; }
    public boolean isAlive() { return isAlive; }

    @Override
    public String toString() {
        return String.format("Author[ID=%d, Name=%s %s, Born=%s, Nationality=%s, Awards=%s, Alive=%s]",
                authorId, firstName, lastName, birthDate, nationality, isAlive);
    }
}