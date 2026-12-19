
import java.io.IOException;
import java.util.ArrayList;

public class StudentManager {

    private ArrayList<Student> students = new ArrayList<Student>();
    private final StudentStorage storage;

    /** In-memory only manager (nothing is saved). */
    public StudentManager() {
        this.storage = null;
    }

    /**
     * Manager backed by persistent storage. Existing records are loaded
     * immediately; changes are saved by addStudent, deleteStudent and save().
     *
     * @throws IOException if the saved data cannot be read
     */
    public StudentManager(StudentStorage storage) throws IOException {
        this.storage = storage;
        this.students.addAll(storage.load());
    }

    /**
     * Writes the current records to storage. Call this after changing a
     * Student directly (name, age or courses), because those changes do not
     * pass through the manager.
     *
     * @return true if saved (or if there is no storage), false if saving failed
     */
    public boolean save() {

        if (storage == null) {
            return true;
        }

        try {
            storage.save(students);
            return true;
        } catch (IOException e) {
            System.out.println("Warning: could not save data: "
                    + e.getMessage());
            return false;
        }
    }

    public boolean addStudent(Student student) {

        if (findStudent(student.getRegistrationNumber()) != null) {
            return false;
        }

        students.add(student);
        save();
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
            save();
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
