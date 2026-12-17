
public class Course {

    private String courseCode;
    private String courseName;
    private int creditUnits;
    private int score;

    public Course(String courseCode, String courseName, int creditUnits) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.creditUnits = creditUnits;
        this.score = -1;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCreditUnits() {
        return creditUnits;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        if (score >= 0 && score <= 100) {
            this.score = score;
        }
    }

    public void displayInfo() {
        System.out.println("Course: " + courseCode + " - " + courseName);
        System.out.println("Credit Units: " + creditUnits);

        if (score == -1) {
            System.out.println("Score: Not yet recorded");
        } else {
            System.out.println("Score: " + score);
            System.out.println("Grade: " +
                    GradeCalculator.getGrade(score));
        }
    }
}
