
import java.util.ArrayList;

public class StudentManager {

    private ArrayList<Student> students = new ArrayList<Student>();

    public boolean addStudent(Student student) {

        if (findStudent(student.getRegistrationNumber()) != null) {
            return false;
        }

        students.add(student);
        return true;
    }

    public void viewStudents() {

        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }

        for (Student student : students) {
            System.out.println("\n---------------------------");
            student.displayInfo();
        }
    }

    public Student findStudent(String registrationNumber) {

        for (Student student : students) {

            if (student.getRegistrationNumber()
                    .equalsIgnoreCase(registrationNumber)) {
                return student;
            }
        }

        return null;
    }

    public void searchStudent(String registrationNumber) {

        Student student = findStudent(registrationNumber);

        if (student != null) {
            System.out.println("Student found!");
            student.displayInfo();
        } else {
            System.out.println("Student not found.");
        }
    }

    public boolean deleteStudent(String registrationNumber) {

        Student student = findStudent(registrationNumber);

        if (student != null) {
            students.remove(student);
            return true;
        }

        return false;
    }

    public int getStudentCount() {
        return students.size();
    }

    public ArrayList<Student> getStudents() {
        return new ArrayList<Student>(students);
    }
}
