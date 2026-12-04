package swimschool;

import java.time.LocalDate;

/** A qualification awarded to a student by an instructor. */
public class Qualification {

    private final String name;
    private final Instructor awardedBy;
    private final LocalDate date;

    public Qualification(String name, Instructor awardedBy, LocalDate date) {
        this.name = name;
        this.awardedBy = awardedBy;
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public Instructor getAwardedBy() {
        return awardedBy;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return name + " (awarded by " + awardedBy.getName() + " on " + date + ")";
    }
}
