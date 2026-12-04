package swimschool;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * Holds all swim school data and the rules for changing it.
 * Methods throw IllegalArgumentException for bad input and
 * IllegalStateException when a rule stops the action.
 */
public class SwimSchool {

    public static final LocalTime FIRST_SLOT = LocalTime.of(17, 0);
    public static final LocalTime LAST_SLOT = LocalTime.of(19, 30);
    public static final int SLOT_MINUTES = 30;

    private final List<Student> students = new ArrayList<>();
    private final List<Instructor> instructors = new ArrayList<>();
    private final List<Lesson> lessons = new ArrayList<>();
    private final List<WaitingListEntry> waitingList = new ArrayList<>();

    private int nextStudentId = 1;
    private int nextInstructorId = 1;
    private int nextLessonId = 1;

    // ------------------------------------------------------------------ slots

    /** All valid lesson start times: 17:00, 17:30 ... 19:30. */
    public static List<LocalTime> timeSlots() {
        List<LocalTime> slots = new ArrayList<>();
        for (LocalTime t = FIRST_SLOT; !t.isAfter(LAST_SLOT); t = t.plusMinutes(SLOT_MINUTES)) {
            slots.add(t);
        }
        return slots;
    }

    public static boolean isValidSlot(LocalTime time) {
        return timeSlots().contains(time);
    }

    // --------------------------------------------------------------- students

    public Student addStudent(String name, Level level) {
        requireName(name);
        if (level == null) {
            throw new IllegalArgumentException("Level is required.");
        }
        Student s = new Student(nextStudentId++, name.trim(), level);
        students.add(s);
        return s;
    }

    public Student findStudent(int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }
        throw new IllegalArgumentException("No student with ID " + id + ".");
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    // ------------------------------------------------------------ instructors

    public Instructor addInstructor(String name) {
        requireName(name);
        Instructor i = new Instructor(nextInstructorId++, name.trim());
        instructors.add(i);
        return i;
    }

    public Instructor findInstructor(int id) {
        for (Instructor i : instructors) {
            if (i.getId() == id) {
                return i;
            }
        }
        throw new IllegalArgumentException("No instructor with ID " + id + ".");
    }

    public List<Instructor> getInstructors() {
        return Collections.unmodifiableList(instructors);
    }

    // ---------------------------------------------------------------- lessons

    public Lesson addLesson(Day day, LocalTime time, Level level, int instructorId) {
        if (day == null || time == null || level == null) {
            throw new IllegalArgumentException("Day, time and level are required.");
        }
        if (!isValidSlot(time)) {
            throw new IllegalArgumentException("Lessons start every 30 minutes from "
                    + FIRST_SLOT + " to " + LAST_SLOT + ".");
        }
        Instructor instructor = findInstructor(instructorId);
        checkInstructorFree(instructor, day, time);

        Lesson lesson = new Lesson(nextLessonId++, day, time, level, instructor);
        lessons.add(lesson);
        instructor.addLesson(lesson);
        return lesson;
    }

    /** Gives a lesson to a different instructor. */
    public void changeInstructor(int lessonId, int instructorId) {
        Lesson lesson = findLesson(lessonId);
        Instructor newInstructor = findInstructor(instructorId);
        if (newInstructor == lesson.getInstructor()) {
            return;
        }
        checkInstructorFree(newInstructor, lesson.getDay(), lesson.getTime());
        if (lesson.getInstructor() != null) {
            lesson.getInstructor().removeLesson(lesson);
        }
        lesson.setInstructor(newInstructor);
        newInstructor.addLesson(lesson);
    }

    public Lesson findLesson(int id) {
        for (Lesson l : lessons) {
            if (l.getId() == id) {
                return l;
            }
        }
        throw new IllegalArgumentException("No lesson with ID " + id + ".");
    }

    /** All lessons, sorted by day then time. */
    public List<Lesson> getLessons() {
        List<Lesson> sorted = new ArrayList<>(lessons);
        sorted.sort(Comparator.comparing(Lesson::getDay)
                .thenComparing(Lesson::getTime)
                .thenComparing(Lesson::getId));
        return sorted;
    }

    /** Lessons at a level that still have a free place, sorted by day then time. */
    public List<Lesson> findAvailableLessons(Level level) {
        List<Lesson> result = new ArrayList<>();
        for (Lesson l : getLessons()) {
            if (l.getLevel() == level && !l.isFull()) {
                result.add(l);
            }
        }
        return result;
    }

    // ------------------------------------------------------------- enrolment

    /**
     * Puts a student in a lesson. A student already in another lesson is moved,
     * because each student attends one lesson a week.
     */
    public void assignStudent(int studentId, int lessonId) {
        Student student = findStudent(studentId);
        Lesson lesson = findLesson(lessonId);

        if (student.getLesson() == lesson) {
            throw new IllegalStateException(student.getName() + " is already in this lesson.");
        }
        if (lesson.getLevel() != student.getLevel()) {
            throw new IllegalStateException("This lesson is " + lesson.getLevel()
                    + " but " + student.getName() + " is " + student.getLevel() + ".");
        }
        if (lesson.isFull()) {
            throw new IllegalStateException("This lesson is full.");
        }

        leaveCurrentLesson(student);
        lesson.addStudent(student);
        student.setLesson(lesson);
        removeFromWaitingList(student);
    }

    /** Takes a student out of their lesson. Returns the lesson they left, or null. */
    public Lesson removeStudentFromLesson(int studentId) {
        Student student = findStudent(studentId);
        if (student.getLesson() == null) {
            throw new IllegalStateException(student.getName() + " is not in a lesson.");
        }
        return leaveCurrentLesson(student);
    }

    private Lesson leaveCurrentLesson(Student student) {
        Lesson old = student.getLesson();
        if (old != null) {
            old.removeStudent(student);
            student.setLesson(null);
        }
        return old;
    }

    // --------------------------------------------------------- qualifications

    public Qualification awardQualification(int studentId, int instructorId, String name) {
        requireName(name);
        Student student = findStudent(studentId);
        Instructor instructor = findInstructor(instructorId);
        Qualification q = new Qualification(name.trim(), instructor, LocalDate.now());
        student.addQualification(q);
        return q;
    }

    /**
     * Moves a student up one level after an instructor's assessment.
     * The student leaves their old lesson, then goes into the first free
     * lesson at the new level, or onto the waiting list if there is none.
     *
     * @return the new lesson, or null if the student was put on the waiting list
     */
    public Lesson promoteStudent(int studentId, int instructorId) {
        Student student = findStudent(studentId);
        Instructor instructor = findInstructor(instructorId);
        Level oldLevel = student.getLevel();
        Level newLevel = oldLevel.next();
        if (newLevel == null) {
            throw new IllegalStateException(student.getName() + " is already at the top level ("
                    + oldLevel + ").");
        }

        student.addQualification(new Qualification(oldLevel + " level passed", instructor, LocalDate.now()));
        leaveCurrentLesson(student);
        removeFromWaitingList(student);
        student.setLevel(newLevel);

        List<Lesson> free = findAvailableLessons(newLevel);
        if (free.isEmpty()) {
            addToWaitingList(student.getId(), newLevel);
            return null;
        }
        assignStudent(student.getId(), free.get(0).getId());
        return free.get(0);
    }

    // ----------------------------------------------------------- waiting list

    public WaitingListEntry addToWaitingList(int studentId, Level level) {
        Student student = findStudent(studentId);
        if (level == null) {
            throw new IllegalArgumentException("Level is required.");
        }
        for (WaitingListEntry e : waitingList) {
            if (e.getStudent() == student) {
                throw new IllegalStateException(student.getName() + " is already on the waiting list.");
            }
        }
        WaitingListEntry entry = new WaitingListEntry(student, level, LocalDate.now());
        waitingList.add(entry);
        return entry;
    }

    /** Removes a student from the waiting list. Returns true if they were on it. */
    public boolean removeFromWaitingList(Student student) {
        Iterator<WaitingListEntry> it = waitingList.iterator();
        while (it.hasNext()) {
            if (it.next().getStudent() == student) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    /** The whole waiting list, oldest first. */
    public List<WaitingListEntry> getWaitingList() {
        return Collections.unmodifiableList(waitingList);
    }

    public List<WaitingListEntry> getWaitingList(Level level) {
        List<WaitingListEntry> result = new ArrayList<>();
        for (WaitingListEntry e : waitingList) {
            if (e.getLevel() == level) {
                result.add(e);
            }
        }
        return result;
    }

    /**
     * Fills free places from the waiting list, first come first served.
     *
     * @return how many students were placed
     */
    public int placeWaitingStudents() {
        int placed = 0;
        for (WaitingListEntry e : new ArrayList<>(waitingList)) {
            Student s = e.getStudent();
            if (s.getLevel() != e.getLevel()) {
                continue;
            }
            List<Lesson> free = findAvailableLessons(e.getLevel());
            if (!free.isEmpty()) {
                assignStudent(s.getId(), free.get(0).getId());
                placed++;
            }
        }
        return placed;
    }

    // ---------------------------------------------------------------- helpers

    private void checkInstructorFree(Instructor instructor, Day day, LocalTime time) {
        for (Lesson l : instructor.getLessons()) {
            if (l.getDay() == day && l.getTime().equals(time)) {
                throw new IllegalStateException(instructor.getName() + " already teaches on "
                        + day + " at " + time + ".");
            }
        }
    }

    private static void requireName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
    }
}
