
import java.util.ArrayList;

public class GradeCalculator {

    public static String getGrade(int score) {

        if (score >= 70) return "A";
        if (score >= 60) return "B";
        if (score >= 50) return "C";
        if (score >= 45) return "D";
        if (score >= 40) return "E";

        return "F";
    }

    public static int getGradePoint(int score) {

        if (score >= 70) return 5;
        if (score >= 60) return 4;
        if (score >= 50) return 3;
        if (score >= 45) return 2;
        if (score >= 40) return 1;

        return 0;
    }

    public static double calculateGPA(ArrayList<Course> courses) {

        int totalCreditPoints = 0;
        int totalCredits = 0;

        for (Course course : courses) {

            if (course.getScore() >= 0) {

                int gradePoint = getGradePoint(course.getScore());

                totalCreditPoints +=
                        gradePoint * course.getCreditUnits();

                totalCredits += course.getCreditUnits();
            }
        }

        if (totalCredits == 0) {
            return -1;
        }

        return (double) totalCreditPoints / totalCredits;
    }
}
