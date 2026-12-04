package swimschool;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A weekly group lesson at a fixed day and time, for one level. */
public class Lesson {

    public static final int MAX_STUDENTS = 4;

    private final int id;
    private final Day day;
    private final LocalTime time;
    private final Level level;
    private Instructor instructor;
    private final List<Student> students = new ArrayList<>();

    public Lesson(int id, Day day, LocalTime time, Level level, Instructor instructor) {
        this.id = id;
        this.day = day;
        this.time = time;
        this.level = level;
        this.instructor = instructor;
    }

    public int getId() {
        return id;
    }

    public Day getDay() {
        return day;
    }

    public LocalTime getTime() {
        return time;
    }

    public Level getLevel() {
        return level;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public int freePlaces() {
        return MAX_STUDENTS - students.size();
    }

    public boolean isFull() {
        return freePlaces() <= 0;
    }

    void addStudent(Student s) {
        students.add(s);
    }

    void removeStudent(Student s) {
        students.remove(s);
    }

    @Override
    public String toString() {
        return String.format("#%-3d %-9s %s  %-8s  %-16s  %d/%d",
                id, day, time, level,
                instructor == null ? "(no instructor)" : instructor.getName(),
                students.size(), MAX_STUDENTS);
    }
}
