package com.internnova.studentmanager.persistence;

import com.internnova.studentmanager.domain.Student;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

public interface StudentRepository {
    List<Student> load() throws IOException;

    void save(Collection<Student> students) throws IOException;
}
