package com.internnova.studentmanager;

import com.internnova.studentmanager.persistence.CsvStudentRepository;
import com.internnova.studentmanager.persistence.StudentRepository;
import com.internnova.studentmanager.service.StudentService;
import com.internnova.studentmanager.ui.ConsoleApp;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        Path dataFile = args.length > 0
                ? Paths.get(args[0])
                : Paths.get("data", "students.csv");

        try {
            StudentRepository repository = new CsvStudentRepository(dataFile);
            StudentService service = new StudentService(repository);
            try (Scanner input = new Scanner(System.in)) {
                new ConsoleApp(service, input, System.out).run();
            }
        } catch (IOException exception) {
            System.err.println("Could not load or access student data: " + exception.getMessage());
            System.exit(1);
        }
    }
}
