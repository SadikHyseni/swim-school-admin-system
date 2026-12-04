package swimschool;

/** Days the swim school runs lessons. */
public enum Day {
    MONDAY("Monday"),
    WEDNESDAY("Wednesday"),
    FRIDAY("Friday");

    private final String label;

    Day(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
