package swimschool;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A student. Attends at most one lesson a week. */
public class Student {

    private final int id;
    private final String name;
    private Level level;
    private Lesson lesson;
    private final List<Qualification> qualifications = new ArrayList<>();

    public Student(int id, String name, Level level) {
        this.id = id;
        this.name = name;
        this.level = level;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Level getLevel() {
        return level;
    }

    void setLevel(Level level) {
        this.level = level;
    }

    /** The student's weekly lesson, or null if they have none. */
    public Lesson getLesson() {
        return lesson;
    }

    void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }

    public List<Qualification> getQualifications() {
        return Collections.unmodifiableList(qualifications);
    }

    void addQualification(Qualification q) {
        qualifications.add(q);
    }

    @Override
    public String toString() {
        return String.format("#%d %s (%s)", id, name, level);
    }
}
