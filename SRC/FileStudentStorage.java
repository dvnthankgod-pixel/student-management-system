import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Stores students in a plain-text, tab-separated file.
 *
 * File format (version 1):
 *   #STUDENT-MANAGEMENT-SYSTEM v1
 *   S <tab> name <tab> age <tab> registrationNumber
 *   C <tab> courseCode <tab> courseName <tab> creditUnits <tab> score
 *
 * A "C" line belongs to the closest "S" line above it. A score of -1 means
 * "not yet recorded". Backslash, tab and line breaks inside text fields are
 * escaped so any name or course title round-trips safely.
 *
 * Saving writes to a temporary file first and then moves it into place, so a
 * crash in the middle of a save cannot leave a half-written data file.
 */
public class FileStudentStorage implements StudentStorage {

    static final String HEADER = "#STUDENT-MANAGEMENT-SYSTEM v1";

    private final Path file;

    public FileStudentStorage(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /**
     * Moves an unreadable data file aside (to "<name>.corrupt-<timestamp>")
     * so it is kept for inspection and is not overwritten by the next save.
     *
     * @return the backup path, or null if there was no file to move
     */
    public Path backupCorruptFile() throws IOException {

        if (!Files.exists(file)) {
            return null;
        }

        Path backup = file.toAbsolutePath().resolveSibling(
                file.getFileName() + ".corrupt-" + System.currentTimeMillis());

        Files.move(file, backup);
        return backup;
    }

    @Override
    public List<Student> load() throws IOException {

        List<Student> students = new ArrayList<Student>();

        if (!Files.exists(file)) {
            return students;
        }

        Set<String> seenRegNumbers = new HashSet<String>();
        Student current = null;
        int lineNumber = 0;

        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\t", -1);

                if (parts[0].equals("S")) {
                    current = parseStudent(parts, lineNumber);

                    String key = current.getRegistrationNumber()
                            .toLowerCase();
                    if (!seenRegNumbers.add(key)) {
                        throw corrupt(lineNumber,
                                "duplicate registration number '"
                                + current.getRegistrationNumber() + "'");
                    }

                    students.add(current);

                } else if (parts[0].equals("C")) {
                    if (current == null) {
                        throw corrupt(lineNumber,
                                "course found before any student");
                    }
                    Course course = parseCourse(parts, lineNumber);
                    if (!current.addCourse(course)) {
                        throw corrupt(lineNumber,
                                "duplicate course '"
                                + course.getCourseCode() + "'");
                    }

                } else {
                    throw corrupt(lineNumber,
                            "unknown record type '" + parts[0] + "'");
                }
            }
        }

        return students;
    }

    @Override
    public void save(List<Student> students) throws IOException {

        Path absolute = file.toAbsolutePath();
        Path parent = absolute.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temp = parent.resolve(absolute.getFileName() + ".tmp");

        try (BufferedWriter writer =
                     Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {

            writer.write(HEADER);
            writer.newLine();

            for (Student student : students) {
                writer.write("S\t" + escape(student.getName())
                        + "\t" + student.getAge()
                        + "\t" + escape(student.getRegistrationNumber()));
                writer.newLine();

                for (Course course : student.getCourses()) {
                    writer.write("C\t" + escape(course.getCourseCode())
                            + "\t" + escape(course.getCourseName())
                            + "\t" + course.getCreditUnits()
                            + "\t" + course.getScore());
                    writer.newLine();
                }
            }
        }

        try {
            Files.move(temp, absolute,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, absolute,
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // ---------- parsing helpers ----------

    private Student parseStudent(String[] parts, int lineNumber)
            throws IOException {

        if (parts.length != 4) {
            throw corrupt(lineNumber, "student record needs 4 fields");
        }

        String name = unescape(parts[1]);
        String regNumber = unescape(parts[3]);
        int age = parseInt(parts[2], "age", lineNumber);

        if (name.trim().isEmpty()) {
            throw corrupt(lineNumber, "student name is empty");
        }
        if (regNumber.trim().isEmpty()) {
            throw corrupt(lineNumber, "registration number is empty");
        }
        if (age < 1) {
            throw corrupt(lineNumber, "age must be positive");
        }

        return new Student(name, age, regNumber);
    }

    private Course parseCourse(String[] parts, int lineNumber)
            throws IOException {

        if (parts.length != 5) {
            throw corrupt(lineNumber, "course record needs 5 fields");
        }

        String code = unescape(parts[1]);
        String name = unescape(parts[2]);
        int credits = parseInt(parts[3], "credit units", lineNumber);
        int score = parseInt(parts[4], "score", lineNumber);

        if (code.trim().isEmpty() || name.trim().isEmpty()) {
            throw corrupt(lineNumber, "course code or name is empty");
        }
        if (credits < 1) {
            throw corrupt(lineNumber, "credit units must be positive");
        }
        if (score < -1 || score > 100) {
            throw corrupt(lineNumber, "score must be -1 or 0-100");
        }

        Course course = new Course(code, name, credits);

        // A new Course starts at -1 (not recorded); setScore only accepts 0-100.
        if (score >= 0) {
            course.setScore(score);
        }

        return course;
    }

    private int parseInt(String value, String field, int lineNumber)
            throws IOException {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw corrupt(lineNumber, field + " is not a whole number");
        }
    }

    private IOException corrupt(int lineNumber, String problem) {
        return new IOException(file + " line " + lineNumber + ": " + problem);
    }

    // ---------- escaping ----------

    static String escape(String text) {
        StringBuilder out = new StringBuilder();
        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\': out.append("\\\\"); break;
                case '\t': out.append("\\t");  break;
                case '\n': out.append("\\n");  break;
                case '\r': out.append("\\r");  break;
                default:   out.append(c);
            }
        }
        return out.toString();
    }

    static String unescape(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                switch (next) {
                    case 't':  out.append('\t'); break;
                    case 'n':  out.append('\n'); break;
                    case 'r':  out.append('\r'); break;
                    case '\\': out.append('\\'); break;
                    default:   out.append('\\').append(next);
                }
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
