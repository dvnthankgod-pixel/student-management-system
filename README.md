
# Student Management and Performance Analytics System

A Java-based console application designed to manage student records, academic courses, grades, and performance calculations.

## Features

- Register new students
- View all registered students
- Search students using registration numbers
- Update student information
- Add courses and academic scores
- Calculate student GPA
- Delete student records
- Prevent duplicate student registration numbers
- Validate student and course information

## Technologies Used

- Java
- Object-Oriented Programming (OOP)
- Java Collections Framework
- Git and GitHub

## Project Structure

```text
student-management-system/
│
├── SRC/
│   ├── Main.java
│   ├── Student.java
│   ├── StudentManager.java
│   ├── Course.java
│   └── GradeCalculator.java
│
├── README.md
└── .gitignore
```

## Requirements

- Java Development Kit (JDK)
- Command Prompt or terminal
- Git (optional, for version control)

## How to Run

Clone the repository:

```bash
git clone https://github.com/dvnthankgod-pixel/student-management-system.git
```

Navigate into the project:

```bash
cd student-management-system
```

Compile the application:

```bash
javac -d out SRC/Main.java SRC/Student.java SRC/StudentManager.java SRC/Course.java SRC/GradeCalculator.java
```

Run the application:

```bash
java -cp out Main
```

## Academic Grading System

| Score | Grade | Grade Point |
|---|---|---|
| 70–100 | A | 5 |
| 60–69 | B | 4 |
| 50–59 | C | 3 |
| 45–49 | D | 2 |
| 40–44 | E | 1 |
| 0–39 | F | 0 |

GPA is calculated using the weighted average of course grade points and credit units.

## Future Improvements

- Persistent data storage
- Automated unit testing
- Graphical user interface
- Student performance reports
- Database integration

## Author

Developed as a software development portfolio project.

## License

MIT License

---

## Application Screenshots

### 1. Main Menu

![Main Menu](screenshots/main-menu.png)

### 2. Student Records

![Student Records](screenshots/student-record.png)

### 3. Persistent Storage

![Persistent Storage](screenshots/persistent-storage.png)

---

## Testing

The project includes an automated test suite covering student registration, grade calculations, GPA calculations, file storage, and error handling.

**Test Results:** 16 passed, 0 failed.

To run the tests:

```bash
javac -d out SRC/*.java
javac -cp out -d out-test test/*.java
java -cp "out;out-test" TestRunner
```
