import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileStudentStorageTest {

    private Path newFile() throws IOException {
        return Files.createTempDirectory("sms-test").resolve("students.txt");
    }

    private void writeRaw(Path file, String content) throws IOException {
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
    }

    private void assertLoadFails(Path file, String expectedFragment) {
        try {
            new FileStudentStorage(file).load();
            throw new AssertionError("expected load to fail with: " + expectedFragment);
        } catch (IOException e) {
            Assert.assertTrue(e.getMessage().contains(expectedFragment),
                    "message should mention '" + expectedFragment
                    + "' but was: " + e.getMessage());
        }
    }

    public void testMissingFileLoadsAsEmpty() throws Exception {
        List<Student> loaded = new FileStudentStorage(newFile()).load();
        Assert.assertEquals(0, loaded.size(), "no file means no students");
    }

    public void testRoundTripKeepsStudentsCoursesAndScores() throws Exception {
        Path file = newFile();
        FileStudentStorage storage = new FileStudentStorage(file);

        Student ada = new Student("Ada Obi", 20, "REG001");
        Course graded = new Course("MTH101", "Calculus", 3);
        graded.setScore(88);
        Course ungraded = new Course("CHM101", "Chemistry", 2);   // score stays -1
        ada.addCourse(graded);
        ada.addCourse(ungraded);

        List<Student> toSave = new ArrayList<Student>();
        toSave.add(ada);
        toSave.add(new Student("Bola", 25, "REG002"));
        storage.save(toSave);

        List<Student> loaded = storage.load();
        Assert.assertEquals(2, loaded.size(), "two students");
        Assert.assertEquals("Ada Obi", loaded.get(0).getName(), "name");
        Assert.assertEquals(20, loaded.get(0).getAge(), "age");
        Assert.assertEquals("REG001", loaded.get(0).getRegistrationNumber(), "reg");
        Assert.assertEquals(2, loaded.get(0).getCourses().size(), "courses");
        Assert.assertEquals(88, loaded.get(0).getCourses().get(0).getScore(), "score");
        Assert.assertEquals(3, loaded.get(0).getCourses().get(0).getCreditUnits(), "credits");
        Assert.assertEquals(-1, loaded.get(0).getCourses().get(1).getScore(),
                "unrecorded score stays -1");
        Assert.assertEquals(0, loaded.get(1).getCourses().size(), "Bola has no courses");
    }

    public void testScoreOfZeroIsNotConfusedWithUnrecorded() throws Exception {
        FileStudentStorage storage = new FileStudentStorage(newFile());
        Student s = new Student("Zed", 19, "REG009");
        Course c = new Course("ART101", "Art", 1);
        c.setScore(0);
        s.addCourse(c);

        List<Student> list = new ArrayList<Student>();
        list.add(s);
        storage.save(list);

        Assert.assertEquals(0, storage.load().get(0).getCourses().get(0).getScore(),
                "a real score of 0 must survive");
    }

    public void testSpecialCharactersRoundTrip() throws Exception {
        FileStudentStorage storage = new FileStudentStorage(newFile());
        String tricky = "Tab\there \\ backslash, \"quotes\", unicode: Ọlá Ñandú | pipe";
        Student s = new Student(tricky, 30, "REG/\\001");

        List<Student> list = new ArrayList<Student>();
        list.add(s);
        storage.save(list);

        Student back = storage.load().get(0);
        Assert.assertEquals(tricky, back.getName(), "name with special characters");
        Assert.assertEquals("REG/\\001", back.getRegistrationNumber(), "reg with special characters");
    }

    public void testSaveOverwritesAndLeavesNoTempFile() throws Exception {
        Path file = newFile();
        FileStudentStorage storage = new FileStudentStorage(file);

        List<Student> list = new ArrayList<Student>();
        list.add(new Student("One", 20, "R1"));
        storage.save(list);

        list.clear();
        storage.save(list);

        Assert.assertEquals(0, storage.load().size(), "second save replaced the first");
        Assert.assertFalse(Files.exists(file.resolveSibling("students.txt.tmp")),
                "temp file cleaned up");
    }

    public void testSaveCreatesMissingParentDirectories() throws Exception {
        Path file = Files.createTempDirectory("sms-test")
                .resolve("nested").resolve("deeper").resolve("students.txt");

        new FileStudentStorage(file).save(new ArrayList<Student>());

        Assert.assertTrue(Files.exists(file), "file and folders created");
    }

    public void testCorruptFilesAreRejectedWithLineNumbers() throws Exception {
        Path file = newFile();

        writeRaw(file, "S\tAda\tnot-a-number\tREG1\n");
        assertLoadFails(file, "line 1");

        writeRaw(file, "C\tMTH101\tMaths\t3\t50\n");
        assertLoadFails(file, "before any student");

        writeRaw(file, "X\twhatever\n");
        assertLoadFails(file, "unknown record type");

        writeRaw(file, "S\tAda\t20\n");
        assertLoadFails(file, "4 fields");

        writeRaw(file, "S\tAda\t20\tREG1\nC\tMTH101\tMaths\t3\t150\n");
        assertLoadFails(file, "score");

        writeRaw(file, "S\tAda\t20\tREG1\nS\tBola\t21\treg1\n");
        assertLoadFails(file, "duplicate registration number");
    }

    public void testBackupCorruptFileMovesItAside() throws Exception {
        Path file = newFile();
        writeRaw(file, "garbage\n");
        FileStudentStorage storage = new FileStudentStorage(file);

        Path backup = storage.backupCorruptFile();

        Assert.assertNotNull(backup, "backup path returned");
        Assert.assertTrue(Files.exists(backup), "backup exists");
        Assert.assertFalse(Files.exists(file), "original moved away");
        Assert.assertEquals(0, storage.load().size(), "fresh start after backup");
    }
}
