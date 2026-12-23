# 🎓 Student Management System

A console-based Student Management System developed using **Core Java and Object-Oriented Programming (OOP)**. This project provides an organized way to manage student records, perform CRUD operations, validate data, and maintain persistent storage using CSV files.

## 🚀 Features

- **Add Students:** Register new students with unique IDs and academic details.
- **View Students:** Display all registered student records.
- **Search Students:** Find student records using their unique ID.
- **Update Records:** Modify existing student information.
- **Delete Records:** Remove student records.
- **Input Validation:** Validate student details and prevent invalid data.
- **CSV File Persistence:** Automatically save and load student records.
- **Unique Course Tracking:** Identify distinct courses using Java Collections.
- **Multithreaded Reporting:** Generate student statistics in a background thread.
- **Data Integrity:** Handle CSV commas, quotation marks, and invalid records.

## 🛠️ Tech Stack

- **Language:** Java (JDK 8+)
- **Concepts:** Object-Oriented Programming
- **Collections:** HashMap, ArrayList, HashSet, TreeSet
- **File Handling:** Java NIO, BufferedReader, BufferedWriter
- **Multithreading:** Runnable and Thread
- **Testing:** Standalone Java Integration Tests
- **Version Control:** Git and GitHub

## 🧠 Core Java Concepts Implemented

| Concept | Implementation |
|---|---|
| Encapsulation | Private fields and controlled access through methods |
| Inheritance | Student class extends Person |
| Abstraction | Abstract Person class |
| Polymorphism | StudentRepository interface |
| Collections Framework | HashMap, ArrayList, HashSet, TreeSet |
| Exception Handling | Input validation and file error handling |
| File Handling | CSV-based persistent storage |
| Multithreading | Background student summary generation |


## 📚 Documentation

Detailed project documentation is available below:

- 📄 [Final Project Report](docs/Final_Project_Report.pdf)
- 📝 [Project Report (Markdown)](docs/PROJECT_REPORT.md)
- 💡 [Java & Git Interview Preparation](docs/INTERVIEW_PREP.md)
- 💻 [Demo Session](docs/demo-session.txt)
- 💾 [Persistence Demonstration](docs/persistence-session.txt)



## 📂 Project Structure

```text
Student Management System/
│
├── data/
│   └── students.csv
│
├── docs/
│   ├── demo-session.txt
│   ├── persistence-session.txt
│   ├── PROJECT_REPORT.md
│   └── INTERVIEW_PREP.md
│
├── screenshots/
│   ├── student-management-output.jpg
│   ├── student-management-output-continued.jpg
│   ├── persistence-output.jpg
│   ├── csv-repository-code.jpg
│   └── student-service-code.jpg
│
├── scripts/
│   ├── run.ps1
│   └── test.ps1
│
├── src/
│   ├── main/java/com/internnova/studentmanager/
│   │   ├── App.java
│   │   ├── domain/
│   │   ├── persistence/
│   │   ├── report/
│   │   ├── service/
│   │   └── ui/
│   │
│   └── test/java/
│
├── tools/
├── .gitignore
└── README.md
```

## ⚙️ Installation and Execution

### Prerequisites

- Java Development Kit (JDK 8 or later)
- Git
- Windows PowerShell

### 1. Clone the repository

```bash
git clone https://github.com/sagar686patel-art/Student-Management-System.git
```

### 2. Navigate to the project directory

```bash
cd "Student Management System"
```

### 3. Run the application

```powershell
.\scripts\run.ps1
```

The script automatically compiles the Java source files and launches the application.

## 🧪 Running Tests

Execute the integration test script:

```powershell
.\scripts\test.ps1
```

The tests cover:

- Student CRUD operations
- Duplicate ID rejection
- Student data validation
- CSV quoting and escaping
- Data persistence after application restart
- Update and delete operations

## 📸 Screenshots

### Student Management Application

![Student Management Output](screenshots/student-management-output.jpg)

### Application Output – Continued

![Student Management Continued](screenshots/student-management-output-continued.jpg)

### CSV Data Persistence

![Persistence Output](screenshots/persistence-output.jpg)

### CSV Repository Implementation

![CSV Repository](screenshots/csv-repository-code.jpg)

## 🔮 Future Improvements

- Integrate MySQL using JDBC for database-backed storage.
- Develop a graphical user interface using Java Swing or JavaFX.
- Implement user authentication and role-based access.
- Add advanced search, sorting, and filtering.
- Introduce JUnit 5 for automated unit testing.
- Implement Maven for dependency and build management.

## 👨‍💻 Author

**Sagar Patel**

Computer Science Engineering | AI & Machine Learning

- GitHub: [sagar686patel-art](https://github.com/sagar686patel-art)
- LinkedIn: [Sagar Patel](https://linkedin.com/in/sagar-angel)
- LeetCode: [sagar_angel4406](https://leetcode.com/u/sagar_angel4406/)

---

⭐ If you find this project useful, consider giving it a star!

**Built with Java ❤️**
