
import java.util.Scanner;

public class Main {

    private static Scanner input = new Scanner(System.in);
    private static StudentManager manager = new StudentManager();

    public static void main(String[] args) {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("   STUDENT MANAGEMENT SYSTEM");
            System.out.println("==================================");
            System.out.println("1. Register Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Add Course and Record Score");
            System.out.println("6. Calculate Student GPA");
            System.out.println("7. Delete Student");
            System.out.println("8. View Student Count");
            System.out.println("9. Exit");
            System.out.println("==================================");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine().trim();

            switch (choice) {

                case "1":
                    registerStudent();
                    break;

                case "2":
                    manager.viewStudents();
                    break;

                case "3":
                    searchStudent();
                    break;

                case "4":
                    updateStudent();
                    break;

                case "5":
                    addCourse();
                    break;

                case "6":
                    calculateGPA();
                    break;

                case "7":
                    deleteStudent();
                    break;

                case "8":
                    System.out.println(
                        "Total registered students: "
                        + manager.getStudentCount()
                    );
                    break;

                case "9":
                    running = false;
                    System.out.println("Thank you for using the system.");
                    break;

                default:
                    System.out.println("Invalid selection. Try again.");
            }
        }

        input.close();
    }

    private static void registerStudent() {

        System.out.println("\n--- STUDENT REGISTRATION ---");

        System.out.print("Enter full name: ");
        String name = input.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        int age = readNumber("Enter age: ", 1, 120);

        System.out.print("Enter registration number: ");
        String regNumber = input.nextLine().trim();

        if (regNumber.isEmpty()) {
            System.out.println("Registration number cannot be empty.");
            return;
        }

        Student student = new Student(name, age, regNumber);

        if (manager.addStudent(student)) {
            System.out.println("Student registered successfully!");
        } else {
            System.out.println("Registration number already exists.");
        }
    }

    private static void searchStudent() {

        System.out.print("Enter registration number: ");
        String regNumber = input.nextLine().trim();

        manager.searchStudent(regNumber);
    }

    private static void updateStudent() {

        System.out.print("Enter student registration number: ");
        String regNumber = input.nextLine().trim();

        Student student = manager.findStudent(regNumber);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("1. Update name");
        System.out.println("2. Update age");

        System.out.print("Choose an option: ");
        String choice = input.nextLine().trim();

        if (choice.equals("1")) {

            System.out.print("Enter new name: ");
            String name = input.nextLine().trim();

            if (name.isEmpty()) {
                System.out.println("Name cannot be empty.");
                return;
            }

            student.setName(name);
            System.out.println("Name updated successfully!");

        } else if (choice.equals("2")) {

            int age = readNumber("Enter new age: ", 1, 120);
            student.setAge(age);

            System.out.println("Age updated successfully!");

        } else {
            System.out.println("Invalid option.");
        }
    }

    private static void addCourse() {

        System.out.print("Enter student registration number: ");
        String regNumber = input.nextLine().trim();

        Student student = manager.findStudent(regNumber);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.print("Enter course code: ");
        String code = input.nextLine().trim();

        System.out.print("Enter course name: ");
        String name = input.nextLine().trim();

        if (code.isEmpty() || name.isEmpty()) {
            System.out.println("Course information cannot be empty.");
            return;
        }

        int credits = readNumber("Enter credit units: ", 1, 10);
        int score = readNumber("Enter examination score: ", 0, 100);

        Course course = new Course(code, name, credits);
        course.setScore(score);

        if (student.addCourse(course)) {
            System.out.println("Course added successfully!");
            System.out.println("Grade: " +
                    GradeCalculator.getGrade(score));
        } else {
            System.out.println("This student already has that course.");
        }
    }

    private static void calculateGPA() {

        System.out.print("Enter student registration number: ");
        String regNumber = input.nextLine().trim();

        Student student = manager.findStudent(regNumber);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        double gpa = GradeCalculator.calculateGPA(
            student.getCourses()
        );

        if (gpa < 0) {
            System.out.println("No graded courses available.");
        } else {
            System.out.printf("Student: %s%n", student.getName());
            System.out.printf("GPA: %.2f / 5.00%n", gpa);
        }
    }

    private static void deleteStudent() {

        System.out.print("Enter registration number: ");
        String regNumber = input.nextLine().trim();

        if (manager.deleteStudent(regNumber)) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println("Student not found.");
        }
    }

    private static int readNumber(
            String message, int minimum, int maximum) {

        while (true) {

            System.out.print(message);
            String value = input.nextLine().trim();

            try {
                int number = Integer.parseInt(value);

                if (number >= minimum && number <= maximum) {
                    return number;
                }

                System.out.println(
                    "Enter a number between "
                    + minimum + " and " + maximum + "."
                );

            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a whole number.");
            }
        }
    }
}
