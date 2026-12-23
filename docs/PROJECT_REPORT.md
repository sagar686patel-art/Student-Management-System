# Week 6 Final Project Report

## 1. Project title

**Student Management System** - a Java console application for maintaining student records.

## 2. Introduction

The application provides a menu-driven way to manage students by ID. It supports creating, viewing, searching, updating, and deleting records. Records are stored in a CSV file so changes remain available after the program exits.

## 3. Objective

Apply the Java concepts from the six-week internship in one complete, maintainable application. The project combines object-oriented design, input and file error handling, collections, persistence, interfaces, an abstract class, and a supporting background task.

## 4. Features

- Add a student with ID, name, course, age, and marks.
- View all students in student-ID order.
- Search by ID, update details, and delete a record.
- Reject invalid values and duplicate IDs.
- Persist every successful change to UTF-8 CSV.
- Display distinct courses and generate a background summary.
- Load sample data on startup and support an alternate data-file path.

## 5. Concepts used

- **Classes, objects, constructors, `this`:** Build and initialize students, services, repositories, and the console application.
- **Encapsulation:** Domain fields are private/final and validated at construction.
- **Abstraction and inheritance:** Abstract `Person` contains shared person data; `Student` extends it.
- **Interfaces and polymorphism:** `StudentRepository` abstracts storage, and `CsvStudentRepository` implements that contract.
- **Static members:** Shared constants describe the valid maximum marks and CSV header.
- **Exception handling:** Invalid input is retried or reported; I/O failures are surfaced clearly.
- **Collections:** `HashMap` indexes by ID, `ArrayList` supports sorted lists and snapshots, and `HashSet` computes unique courses.
- **File handling:** NIO and buffered UTF-8 streams load and save CSV; a temporary file is moved into place to reduce partial-write risk.
- **Multithreading:** `StudentSummaryTask` calculates a report on a named worker thread using a stable snapshot.

## 6. Project structure

```text
src/main/java/com/internnova/studentmanager/
|-- App.java
|-- domain/
|   |-- Person.java
|   `-- Student.java
|-- persistence/
|   |-- StudentRepository.java
|   `-- CsvStudentRepository.java
|-- report/
|   `-- StudentSummaryTask.java
|-- service/
|   `-- StudentService.java
`-- ui/
    `-- ConsoleApp.java
src/test/java/com/internnova/studentmanager/StudentServiceTest.java
data/students.csv
scripts/run.ps1
scripts/test.ps1
```

## 7. Code screenshots

The project includes source screenshots showing the service's collection-backed operations and the CSV repository's file persistence and encoding:

- ![Student service source](../screenshots/student-service-code.jpg)
- ![CSV repository source](../screenshots/csv-repository-code.jpg)

## 8. Output screenshots

These are rendered captures of output from actual application runs. The first run demonstrates CRUD operations and the worker-thread summary; the second run confirms data persisted after restart.

- ![Student management workflow output](../screenshots/student-management-output.jpg)
- ![Student management workflow continued](../screenshots/student-management-output-continued.jpg)
- ![Persistence after restart output](../screenshots/persistence-output.jpg)

The full text transcripts are also available as [demo-session.txt](demo-session.txt) and [persistence-session.txt](persistence-session.txt).

## 9. Challenges faced

- **Keeping file data valid:** CSV values can contain commas or quotes. The repository quotes/escapes fields and tests a round trip with both.
- **Avoiding lost or partially written records:** Mutations are saved before replacing the service's in-memory map. File writes use a temporary file and atomic move when supported.
- **Handling invalid user input:** Numeric and domain constraints are checked before a record is saved, and invalid menu input does not terminate the application.
- **Running work concurrently without unsafe shared state:** The summary worker receives a snapshot instead of iterating over the live `HashMap`.
- **Verifying behavior without external dependencies:** A standalone integration test checks CRUD, validation, CSV escaping, and reload behavior using a temporary directory.

## 10. Conclusion

The project brings together the internship's core Java topics in a functional application. It demonstrates how separating the domain, service, persistence, and user-interface layers makes the program easier to test and extend. The implementation also highlights practical concerns such as data validation, predictable file updates, and thread-safe snapshots.

## Validation

The project is compiled with `javac -Xlint:all`; the standalone integration test passes. The committed sample data is not changed by the test. Demonstration transcripts and screenshots are included in the repository.
