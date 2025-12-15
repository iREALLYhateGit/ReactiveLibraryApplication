package records;

public record Address(String street, String city, String postalCode) {
    @Override
    public String toString() {
        return String.format("%s, %s, %s", street, city, postalCode);
    }
}