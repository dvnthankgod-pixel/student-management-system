
import java.util.ArrayList;

public class Student {

    private String name;
    private int age;
    private String registrationNumber;
    private ArrayList<Course> courses;

    public Student(String name, int age, String registrationNumber) {
        this.name = name;
        this.age = age;
        this.registrationNumber = registrationNumber;
        this.courses = new ArrayList<Course>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age > 0) {
            this.age = age;
        }
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public ArrayList<Course> getCourses() {
        return courses;
    }

    public boolean addCourse(Course course) {
        for (Course existing : courses) {
            if (existing.getCourseCode().equalsIgnoreCase(
                    course.getCourseCode())) {
                return false;
            }
        }

        courses.add(course);
        return true;
    }

    public void displayInfo() {
        System.out.println("\nStudent Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Registration Number: " + registrationNumber);
        System.out.println("Registered Courses: " + courses.size());

        for (Course course : courses) {
            course.displayInfo();
        }
    }
}
