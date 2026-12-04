package swimschool;

import java.time.LocalDate;

/** A student waiting for a place in a lesson at a given level. */
public class WaitingListEntry {

    private final Student student;
    private final Level level;
    private final LocalDate added;

    public WaitingListEntry(Student student, Level level, LocalDate added) {
        this.student = student;
        this.level = level;
        this.added = added;
    }

    public Student getStudent() {
        return student;
    }

    public Level getLevel() {
        return level;
    }

    public LocalDate getAdded() {
        return added;
    }

    @Override
    public String toString() {
        return student.getName() + " - waiting for " + level + " (since " + added + ")";
    }
}
