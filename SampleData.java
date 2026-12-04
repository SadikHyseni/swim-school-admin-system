package swimschool;

import java.time.LocalTime;
import java.util.List;

/** Hard-coded starting data. Nothing is saved between runs. */
public final class SampleData {

    private SampleData() {
    }

    public static SwimSchool create() {
        SwimSchool school = new SwimSchool();

        String[] instructorNames = {"Helen Carter", "James Okafor", "Maria Lopez", "Tom Byrne"};
        for (String n : instructorNames) {
            school.addInstructor(n);
        }

        // One lesson in every slot. Levels and instructors rotate.
        Level[] levels = Level.values();
        List<LocalTime> slots = SwimSchool.timeSlots();
        int n = 0;
        for (Day day : Day.values()) {
            for (LocalTime time : slots) {
                Level level = levels[n % levels.length];
                int instructorId = (n % instructorNames.length) + 1;
                school.addLesson(day, time, level, instructorId);
                n++;
            }
        }

        Object[][] studentData = {
            {"Amelia Brown", Level.NOVICE}, {"Oliver Smith", Level.NOVICE},
            {"Isla Jones", Level.NOVICE}, {"Noah Taylor", Level.NOVICE},
            {"Ava Wilson", Level.NOVICE}, {"Leo Davies", Level.NOVICE},
            {"Mia Evans", Level.NOVICE}, {"Jack Thomas", Level.NOVICE},
            {"Lily Roberts", Level.IMPROVER}, {"Harry Johnson", Level.IMPROVER},
            {"Grace Walker", Level.IMPROVER}, {"George Wright", Level.IMPROVER},
            {"Freya Hall", Level.IMPROVER}, {"Charlie Green", Level.IMPROVER},
            {"Ella King", Level.ADVANCED}, {"Oscar Hill", Level.ADVANCED},
            {"Sophie Clarke", Level.ADVANCED}, {"Arthur Scott", Level.ADVANCED},
            {"Poppy Adams", Level.ADVANCED}, {"Alfie Baker", Level.NOVICE},
        };
        for (Object[] row : studentData) {
            school.addStudent((String) row[0], (Level) row[1]);
        }

        // Fill the first Novice lesson (Monday 17:00) so it shows as full.
        int mondayNovice = school.getLessons().get(0).getId();
        for (int id = 1; id <= 4; id++) {
            school.assignStudent(id, mondayNovice);
        }
        // Spread the rest over the first free lesson at their level,
        // leaving the last few unplaced.
        for (int id = 5; id <= 17; id++) {
            Student s = school.findStudent(id);
            List<Lesson> free = school.findAvailableLessons(s.getLevel());
            school.assignStudent(id, free.get(0).getId());
        }

        // Some qualifications.
        school.awardQualification(9, 1, "10m swim");
        school.awardQualification(9, 1, "Water safety");
        school.awardQualification(15, 2, "100m swim");
        school.awardQualification(15, 2, "Novice level passed");
        school.awardQualification(15, 2, "Improver level passed");
        school.awardQualification(2, 3, "5m swim");

        // Waiting list.
        school.addToWaitingList(18, Level.ADVANCED);
        school.addToWaitingList(19, Level.ADVANCED);
        school.addToWaitingList(20, Level.NOVICE);

        return school;
    }
}
