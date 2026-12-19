import java.io.IOException;
import java.util.List;

/**
 * Abstraction over where student records are kept.
 * FileStudentStorage is the current implementation; a database-backed
 * implementation (for example MySQL) can be added later without changing
 * StudentManager or Main.
 */
public interface StudentStorage {

    /** Loads all saved students. Returns an empty list if nothing is saved yet. */
    List<Student> load() throws IOException;

    /** Replaces the saved records with the given students. */
    void save(List<Student> students) throws IOException;
}
