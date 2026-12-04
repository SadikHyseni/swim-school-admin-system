package swimschool;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** An instructor. Qualified to teach every level and can take several lessons a week. */
public class Instructor {

    private final int id;
    private final String name;
    private final List<Lesson> lessons = new ArrayList<>();

    public Instructor(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Lesson> getLessons() {
        return Collections.unmodifiableList(lessons);
    }

    void addLesson(Lesson lesson) {
        lessons.add(lesson);
    }

    void removeLesson(Lesson lesson) {
        lessons.remove(lesson);
    }

    @Override
    public String toString() {
        return String.format("#%d %s", id, name);
    }
}
