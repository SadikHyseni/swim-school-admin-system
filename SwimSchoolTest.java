package swimschool;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.time.LocalTime;
import org.junit.Before;
import org.junit.Test;

public class SwimSchoolTest {

    private SwimSchool school;
    private Instructor helen;
    private Lesson novice;

    @Before
    public void setUp() {
        school = new SwimSchool();
        helen = school.addInstructor("Helen");
        novice = school.addLesson(Day.MONDAY, LocalTime.of(17, 0), Level.NOVICE, helen.getId());
    }

    @Test
    public void timeSlotsRunFrom1700To1930() {
        assertEquals(6, SwimSchool.timeSlots().size());
        assertEquals(LocalTime.of(17, 0), SwimSchool.timeSlots().get(0));
        assertEquals(LocalTime.of(19, 30), SwimSchool.timeSlots().get(5));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsLessonOutsideSlots() {
        school.addLesson(Day.MONDAY, LocalTime.of(16, 30), Level.NOVICE, helen.getId());
    }

    @Test(expected = IllegalStateException.class)
    public void instructorCannotTeachTwoLessonsAtOnce() {
        school.addLesson(Day.MONDAY, LocalTime.of(17, 0), Level.ADVANCED, helen.getId());
    }

    @Test
    public void assignsStudentToLesson() {
        Student s = school.addStudent("Amy", Level.NOVICE);
        school.assignStudent(s.getId(), novice.getId());
        assertSame(novice, s.getLesson());
        assertEquals(1, novice.getStudents().size());
    }

    @Test(expected = IllegalStateException.class)
    public void rejectsWrongLevel() {
        Student s = school.addStudent("Amy", Level.ADVANCED);
        school.assignStudent(s.getId(), novice.getId());
    }

    @Test(expected = IllegalStateException.class)
    public void lessonHoldsAtMostFourStudents() {
        for (int i = 0; i < Lesson.MAX_STUDENTS + 1; i++) {
            Student s = school.addStudent("S" + i, Level.NOVICE);
            school.assignStudent(s.getId(), novice.getId());
        }
    }

    @Test
    public void movingStudentLeavesOldLesson() {
        Lesson other = school.addLesson(Day.FRIDAY, LocalTime.of(18, 0), Level.NOVICE, helen.getId());
        Student s = school.addStudent("Amy", Level.NOVICE);
        school.assignStudent(s.getId(), novice.getId());
        school.assignStudent(s.getId(), other.getId());
        assertTrue(novice.getStudents().isEmpty());
        assertSame(other, s.getLesson());
    }

    @Test
    public void promotionGoesToWaitingListWhenNoSpace() {
        Student s = school.addStudent("Amy", Level.NOVICE);
        school.assignStudent(s.getId(), novice.getId());

        Lesson result = school.promoteStudent(s.getId(), helen.getId());

        assertNull(result);
        assertEquals(Level.IMPROVER, s.getLevel());
        assertNull(s.getLesson());
        assertEquals(1, school.getWaitingList(Level.IMPROVER).size());
        assertEquals(1, s.getQualifications().size());
    }

    @Test
    public void promotionPlacesStudentWhenSpace() {
        Lesson improver = school.addLesson(Day.WEDNESDAY, LocalTime.of(17, 30), Level.IMPROVER, helen.getId());
        Student s = school.addStudent("Amy", Level.NOVICE);

        assertSame(improver, school.promoteStudent(s.getId(), helen.getId()));
        assertSame(improver, s.getLesson());
    }

    @Test(expected = IllegalStateException.class)
    public void cannotPromoteAdvanced() {
        Student s = school.addStudent("Amy", Level.ADVANCED);
        school.promoteStudent(s.getId(), helen.getId());
    }

    @Test
    public void waitingStudentsArePlacedWhenSpaceFrees() {
        Student s = school.addStudent("Amy", Level.NOVICE);
        school.addToWaitingList(s.getId(), Level.NOVICE);

        assertEquals(1, school.placeWaitingStudents());
        assertSame(novice, s.getLesson());
        assertTrue(school.getWaitingList().isEmpty());
    }

    @Test
    public void sampleDataLoads() {
        SwimSchool sample = SampleData.create();
        assertEquals(18, sample.getLessons().size());
        assertTrue(sample.getLessons().get(0).isFull());
    }
}
