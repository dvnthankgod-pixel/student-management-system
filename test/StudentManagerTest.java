import java.nio.file.Files;
import java.nio.file.Path;

public class StudentManagerTest {

    public void testDuplicateRegistrationNumbersAreRejectedCaseInsensitively() {
        StudentManager manager = new StudentManager();

        Assert.assertTrue(manager.addStudent(new Student("Ada", 20, "REG001")),
                "first add succeeds");
        Assert.assertFalse(manager.addStudent(new Student("Bola", 21, "reg001")),
                "same reg number, different case, is rejected");
        Assert.assertEquals(1, manager.getStudentCount(), "only one student kept");
    }

    public void testFindAndDeleteStudent() {
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student("Ada", 20, "REG001"));

        Assert.assertNotNull(manager.findStudent("reg001"), "found ignoring case");
        Assert.assertTrue(manager.deleteStudent("REG001"), "delete succeeds");
        Assert.assertNull(manager.findStudent("REG001"), "gone after delete");
        Assert.assertFalse(manager.deleteStudent("REG001"), "second delete fails");
    }

    public void testInMemoryManagerSaveIsHarmless() {
        StudentManager manager = new StudentManager();
        Assert.assertTrue(manager.save(), "save with no storage is a no-op");
    }

    public void testAddAndDeleteArePersistedAutomatically() throws Exception {
        Path dir = Files.createTempDirectory("sms-test");
        Path file = dir.resolve("students.txt");

        StudentManager first = new StudentManager(new FileStudentStorage(file));
        first.addStudent(new Student("Ada", 20, "REG001"));
        first.addStudent(new Student("Bola", 21, "REG002"));
        first.deleteStudent("REG001");

        StudentManager second = new StudentManager(new FileStudentStorage(file));
        Assert.assertEquals(1, second.getStudentCount(), "one student survives");
        Assert.assertNotNull(second.findStudent("REG002"), "Bola was saved");
        Assert.assertNull(second.findStudent("REG001"), "Ada's deletion was saved");
    }

    public void testDirectEditsArePersistedAfterSave() throws Exception {
        Path dir = Files.createTempDirectory("sms-test");
        Path file = dir.resolve("students.txt");

        StudentManager first = new StudentManager(new FileStudentStorage(file));
        Student ada = new Student("Ada", 20, "REG001");
        first.addStudent(ada);

        // Main edits students directly, then calls save()
        ada.setName("Ada Lovelace");
        ada.setAge(22);
        Course course = new Course("MTH101", "Maths", 3);
        course.setScore(75);
        ada.addCourse(course);
        first.save();

        Student loaded = new StudentManager(new FileStudentStorage(file))
                .findStudent("REG001");
        Assert.assertEquals("Ada Lovelace", loaded.getName(), "name saved");
        Assert.assertEquals(22, loaded.getAge(), "age saved");
        Assert.assertEquals(1, loaded.getCourses().size(), "course saved");
        Assert.assertEquals(75, loaded.getCourses().get(0).getScore(), "score saved");
    }
}
