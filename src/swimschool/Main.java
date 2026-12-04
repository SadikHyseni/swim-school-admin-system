package swimschool;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Text menu for the swim school admin system. */
public class Main {

    private final SwimSchool school;
    private final Scanner in;

    public Main(SwimSchool school, Scanner in) {
        this.school = school;
        this.in = in;
    }

    public static void main(String[] args) {
        new Main(SampleData.create(), new Scanner(System.in)).run();
    }

    public void run() {
        System.out.println("=== Swim School Admin System ===");
        while (true) {
            printMenu();
            int choice = readInt("Choose an option: ");
            if (choice == 0) {
                System.out.println("Goodbye.");
                return;
            }
            try {
                handle(choice);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("--- Lessons ---");
        System.out.println(" 1. View timetable");
        System.out.println(" 2. View lesson details");
        System.out.println(" 3. Find lessons with free places");
        System.out.println(" 4. Add lesson");
        System.out.println(" 5. Change a lesson's instructor");
        System.out.println("--- Students ---");
        System.out.println(" 6. List students");
        System.out.println(" 7. View student details");
        System.out.println(" 8. Add student");
        System.out.println(" 9. Assign student to lesson");
        System.out.println("10. Remove student from lesson");
        System.out.println("11. Award qualification");
        System.out.println("12. Move student up a level");
        System.out.println("--- Instructors ---");
        System.out.println("13. List instructors");
        System.out.println("14. View instructor details");
        System.out.println("15. Add instructor");
        System.out.println("--- Waiting list ---");
        System.out.println("16. View waiting list");
        System.out.println("17. Add student to waiting list");
        System.out.println("18. Place waiting students in free lessons");
        System.out.println(" 0. Exit");
    }

    private void handle(int choice) {
        switch (choice) {
            case 1: showTimetable(); break;
            case 2: showLesson(); break;
            case 3: showFreeLessons(); break;
            case 4: addLesson(); break;
            case 5: changeInstructor(); break;
            case 6: listStudents(); break;
            case 7: showStudent(); break;
            case 8: addStudent(); break;
            case 9: assignStudent(); break;
            case 10: removeStudent(); break;
            case 11: awardQualification(); break;
            case 12: promoteStudent(); break;
            case 13: listInstructors(); break;
            case 14: showInstructor(); break;
            case 15: addInstructor(); break;
            case 16: showWaitingList(); break;
            case 17: addToWaitingList(); break;
            case 18: placeWaiting(); break;
            default: System.out.println("Please pick a number from the menu.");
        }
    }

    // ---------------------------------------------------------------- lessons

    private void showTimetable() {
        System.out.println("ID   Day       Time   Level     Instructor        Places");
        Day current = null;
        for (Lesson l : school.getLessons()) {
            if (l.getDay() != current) {
                current = l.getDay();
                System.out.println("-------------------------------------------------------");
            }
            System.out.println(l);
        }
    }

    private void showLesson() {
        Lesson l = school.findLesson(readInt("Lesson ID: "));
        System.out.println(l.getDay() + " " + l.getTime() + " - " + l.getLevel());
        System.out.println("Instructor: " + (l.getInstructor() == null ? "none" : l.getInstructor().getName()));
        System.out.println("Places: " + l.getStudents().size() + "/" + Lesson.MAX_STUDENTS
                + (l.isFull() ? " (FULL)" : ""));
        if (l.getStudents().isEmpty()) {
            System.out.println("No students yet.");
        }
        for (Student s : l.getStudents()) {
            System.out.println("  " + s);
        }
    }

    private void showFreeLessons() {
        Level level = readLevel();
        List<Lesson> free = school.findAvailableLessons(level);
        if (free.isEmpty()) {
            System.out.println("No " + level + " lessons have free places.");
            return;
        }
        for (Lesson l : free) {
            System.out.println(l + "  (" + l.freePlaces() + " free)");
        }
    }

    private void addLesson() {
        Day day = readDay();
        LocalTime time = readTime();
        Level level = readLevel();
        listInstructors();
        int instructorId = readInt("Instructor ID: ");
        Lesson l = school.addLesson(day, time, level, instructorId);
        System.out.println("Added lesson " + l);
    }

    private void changeInstructor() {
        int lessonId = readInt("Lesson ID: ");
        listInstructors();
        int instructorId = readInt("New instructor ID: ");
        school.changeInstructor(lessonId, instructorId);
        System.out.println("Updated: " + school.findLesson(lessonId));
    }

    // --------------------------------------------------------------- students

    private void listStudents() {
        for (Student s : school.getStudents()) {
            Lesson l = s.getLesson();
            System.out.println(s + " - " + (l == null ? "no lesson"
                    : l.getDay() + " " + l.getTime()));
        }
    }

    private void showStudent() {
        Student s = school.findStudent(readInt("Student ID: "));
        System.out.println(s.getName() + " (ID " + s.getId() + ")");
        System.out.println("Level: " + s.getLevel());
        Lesson l = s.getLesson();
        System.out.println("Lesson: " + (l == null ? "none"
                : l.getDay() + " " + l.getTime() + " with "
                + (l.getInstructor() == null ? "no instructor" : l.getInstructor().getName())));
        for (WaitingListEntry e : school.getWaitingList()) {
            if (e.getStudent() == s) {
                System.out.println("On waiting list for " + e.getLevel() + " since " + e.getAdded());
            }
        }
        System.out.println("Qualifications:");
        if (s.getQualifications().isEmpty()) {
            System.out.println("  none");
        }
        for (Qualification q : s.getQualifications()) {
            System.out.println("  " + q);
        }
    }

    private void addStudent() {
        String name = readLine("Student name: ");
        Level level = readLevel();
        Student s = school.addStudent(name, level);
        System.out.println("Added " + s);

        List<Lesson> free = school.findAvailableLessons(level);
        if (free.isEmpty()) {
            if (readYesNo("No " + level + " lessons have space. Add to waiting list? (y/n): ")) {
                school.addToWaitingList(s.getId(), level);
                System.out.println("Added to the waiting list.");
            }
            return;
        }
        if (readYesNo("Assign to a lesson now? (y/n): ")) {
            for (Lesson l : free) {
                System.out.println(l);
            }
            school.assignStudent(s.getId(), readInt("Lesson ID: "));
            System.out.println("Assigned.");
        }
    }

    private void assignStudent() {
        Student s = school.findStudent(readInt("Student ID: "));
        List<Lesson> free = school.findAvailableLessons(s.getLevel());
        if (free.isEmpty()) {
            System.out.println("No " + s.getLevel() + " lessons have free places.");
            if (readYesNo("Add " + s.getName() + " to the waiting list? (y/n): ")) {
                school.addToWaitingList(s.getId(), s.getLevel());
                System.out.println("Added to the waiting list.");
            }
            return;
        }
        System.out.println("Lessons with space for " + s.getLevel() + ":");
        for (Lesson l : free) {
            System.out.println(l);
        }
        school.assignStudent(s.getId(), readInt("Lesson ID: "));
        System.out.println(s.getName() + " assigned to " + s.getLesson().getDay()
                + " " + s.getLesson().getTime() + ".");
    }

    private void removeStudent() {
        int id = readInt("Student ID: ");
        Lesson old = school.removeStudentFromLesson(id);
        System.out.println("Removed from " + old.getDay() + " " + old.getTime() + ".");
        if (!school.getWaitingList(old.getLevel()).isEmpty()) {
            System.out.println("Note: " + school.getWaitingList(old.getLevel()).size()
                    + " student(s) are waiting for a " + old.getLevel()
                    + " place. Use option 18 to place them.");
        }
    }

    private void awardQualification() {
        int studentId = readInt("Student ID: ");
        int instructorId = readInt("Awarding instructor ID: ");
        String name = readLine("Qualification (e.g. 25m swim): ");
        Qualification q = school.awardQualification(studentId, instructorId, name);
        System.out.println("Awarded " + q);
    }

    private void promoteStudent() {
        Student s = school.findStudent(readInt("Student ID: "));
        int instructorId = readInt("Assessing instructor ID: ");
        Level from = s.getLevel();
        Lesson newLesson = school.promoteStudent(s.getId(), instructorId);
        System.out.println(s.getName() + " moved from " + from + " to " + s.getLevel() + ".");
        if (newLesson == null) {
            System.out.println("No " + s.getLevel() + " lesson had space, so they are on the waiting list.");
        } else {
            System.out.println("New lesson: " + newLesson.getDay() + " " + newLesson.getTime() + ".");
        }
    }

    // ------------------------------------------------------------ instructors

    private void listInstructors() {
        for (Instructor i : school.getInstructors()) {
            System.out.println(i + " - " + i.getLessons().size() + " lesson(s) a week");
        }
    }

    private void showInstructor() {
        Instructor i = school.findInstructor(readInt("Instructor ID: "));
        System.out.println(i.getName() + " (ID " + i.getId() + ")");
        System.out.println("Lessons:");
        if (i.getLessons().isEmpty()) {
            System.out.println("  none");
        }
        for (Lesson l : school.getLessons()) {
            if (l.getInstructor() == i) {
                System.out.println("  " + l);
            }
        }
    }

    private void addInstructor() {
        Instructor i = school.addInstructor(readLine("Instructor name: "));
        System.out.println("Added " + i);
    }

    // ----------------------------------------------------------- waiting list

    private void showWaitingList() {
        if (school.getWaitingList().isEmpty()) {
            System.out.println("The waiting list is empty.");
            return;
        }
        for (Level level : Level.values()) {
            List<WaitingListEntry> entries = school.getWaitingList(level);
            System.out.println(level + " (" + entries.size() + "):");
            for (WaitingListEntry e : entries) {
                System.out.println("  #" + e.getStudent().getId() + " " + e);
            }
        }
    }

    private void addToWaitingList() {
        Student s = school.findStudent(readInt("Student ID: "));
        school.addToWaitingList(s.getId(), s.getLevel());
        System.out.println(s.getName() + " added to the " + s.getLevel() + " waiting list.");
    }

    private void placeWaiting() {
        int placed = school.placeWaitingStudents();
        System.out.println(placed + " student(s) placed in lessons.");
    }

    // ------------------------------------------------------------------ input

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt).toLowerCase();
            if (line.startsWith("y")) {
                return true;
            }
            if (line.startsWith("n")) {
                return false;
            }
        }
    }

    private Level readLevel() {
        Level[] levels = Level.values();
        for (int i = 0; i < levels.length; i++) {
            System.out.println((i + 1) + ". " + levels[i]);
        }
        while (true) {
            int n = readInt("Level: ");
            if (n >= 1 && n <= levels.length) {
                return levels[n - 1];
            }
            System.out.println("Pick 1-" + levels.length + ".");
        }
    }

    private Day readDay() {
        Day[] days = Day.values();
        for (int i = 0; i < days.length; i++) {
            System.out.println((i + 1) + ". " + days[i]);
        }
        while (true) {
            int n = readInt("Day: ");
            if (n >= 1 && n <= days.length) {
                return days[n - 1];
            }
            System.out.println("Pick 1-" + days.length + ".");
        }
    }

    private LocalTime readTime() {
        while (true) {
            String line = readLine("Start time (17:00-19:30, every 30 min): ");
            try {
                LocalTime t = LocalTime.parse(line.length() == 4 ? "0" + line : line);
                if (SwimSchool.isValidSlot(t)) {
                    return t;
                }
            } catch (DateTimeParseException e) {
                // fall through
            }
            System.out.println("Use HH:MM, e.g. 17:30.");
        }
    }
}
