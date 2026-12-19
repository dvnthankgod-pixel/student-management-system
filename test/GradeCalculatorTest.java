import java.util.ArrayList;

public class GradeCalculatorTest {

    public void testGradeBoundaries() {
        Assert.assertEquals("A", GradeCalculator.getGrade(70), "70 is A");
        Assert.assertEquals("B", GradeCalculator.getGrade(69), "69 is B");
        Assert.assertEquals("B", GradeCalculator.getGrade(60), "60 is B");
        Assert.assertEquals("C", GradeCalculator.getGrade(50), "50 is C");
        Assert.assertEquals("D", GradeCalculator.getGrade(45), "45 is D");
        Assert.assertEquals("E", GradeCalculator.getGrade(40), "40 is E");
        Assert.assertEquals("F", GradeCalculator.getGrade(39), "39 is F");
    }

    public void testGpaIsWeightedByCreditUnits() {
        ArrayList<Course> courses = new ArrayList<Course>();

        Course a = new Course("MTH101", "Maths", 3);
        a.setScore(80);                       // 5 points x 3 units = 15
        Course c = new Course("PHY101", "Physics", 1);
        c.setScore(55);                       // 3 points x 1 unit  = 3
        courses.add(a);
        courses.add(c);

        Assert.assertEquals(4.5, GradeCalculator.calculateGPA(courses), 0.0001,
                "(15 + 3) / 4 units");
    }

    public void testGpaIgnoresUngradedCoursesAndReturnsMinusOneWhenNone() {
        ArrayList<Course> courses = new ArrayList<Course>();
        courses.add(new Course("CHM101", "Chemistry", 2));   // no score yet

        Assert.assertEquals(-1.0, GradeCalculator.calculateGPA(courses), 0.0001,
                "no graded courses");
    }
}
