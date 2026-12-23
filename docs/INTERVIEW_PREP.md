# Java Final Project Interview Preparation

Use these as concise starting answers. Be ready to point to the matching class or demonstrate the behavior in the application.

## OOP concepts

**1. What are the four main OOP principles?**
Encapsulation keeps state behind a controlled API; abstraction exposes important behavior and hides implementation details; inheritance reuses and specializes a parent type; polymorphism lets different implementations be used through a shared type.

**2. How does this project use encapsulation?**
`Person` and `Student` keep their fields private and final. Constructors validate the values, and callers use getters rather than directly changing a record.

**3. Where is inheritance used?**
`Student` extends abstract `Person`, inheriting the validated name and age fields and providing its student role.

**4. What is polymorphism in this project?**
`StudentRepository` is an interface. The application depends on that interface, while `CsvStudentRepository` supplies the CSV implementation. Another repository could be substituted without changing the service.

**5. Why use constructors and `this`?**
Constructors establish a valid object at creation time. `this` distinguishes an object's fields from similarly named parameters and makes ownership clear.

## Exceptions and validation

**6. How does the program handle invalid input?**
The console validates numeric input in retry loops, checks allowed ranges, and reports errors. The `Student` constructor provides a second validation boundary for domain rules.

**7. What happens when the CSV cannot be read or written?**
Repository methods expose `IOException`. The application reports a clear message; failed writes do not replace in-memory records before persistence succeeds.

## Collections

**8. Why use a `HashMap` for students?**
Student IDs are unique keys, so a `HashMap<Integer, Student>` supports direct lookup and duplicate detection.

**9. Why also use an `ArrayList`?**
The service returns a sorted list for display and snapshots. A list is convenient for ordered traversal even though the primary store is keyed by ID.

**10. Why use a `HashSet` for courses?**
A set naturally removes duplicate course names. The UI presents the resulting courses in sorted order.

**11. What is the difference between `HashMap` and `HashSet`?**
A map associates each unique key with a value. A set stores unique elements without an associated value. A set is commonly backed by a map internally.

## Interfaces and abstract classes

**12. What is an interface?**
An interface defines a contract that implementing classes agree to provide. `StudentRepository` describes load and save operations without tying the service to CSV details.

**13. What is an abstract class, and how is it different from an interface?**
An abstract class can hold shared state and implementation and cannot be instantiated directly. An interface defines a capability/contract and lets a class implement multiple interfaces. Here `Person` shares name/age state; `StudentRepository` describes persistence behavior.

## Files and persistence

**14. How are records persisted?**
The repository reads and writes UTF-8 CSV using buffered NIO streams and try-with-resources. It quotes commas and double quotes correctly and writes through a temporary file before replacing the data file.

**15. Why use try-with-resources?**
It closes readers and writers reliably, including when an exception occurs, which avoids resource leaks.

## Multithreading

**16. What does `Thread.start()` do?**
It asks the JVM to schedule a new thread and then invokes that thread's `run()` method. Calling `run()` directly would execute on the current thread.

**17. What is the background thread in this application doing?**
It calculates a summary from a snapshot of students so the work is independent of future changes to the live collection. The UI can keep accepting input while the summary runs and waits for active work before exiting.

**18. Why can thread output appear in a different order?**
The scheduler determines when each thread runs. The application does not depend on a particular ordering; the summary's lines are emitted by the worker.

## Git and GitHub

**19. What is the difference between `git add`, `git commit`, and `git push`?**
`git add` stages selected local changes, `git commit` records a snapshot in local history, and `git push` sends commits to a remote repository.

**20. How would you make a focused project commit?**
Check `git status`, stage only `Week6_Final_Project`, review the staged diff, commit with a descriptive message, and push the branch to the configured remote.
