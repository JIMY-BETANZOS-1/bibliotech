package com.bibliotech.repository;

import com.bibliotech.model.Student;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Almacenamiento en memoria: se usa en las pruebas y cuando no está activo el perfil "postgres". */
@Repository
@Profile("!postgres")
public class StudentRepository implements StudentStore {

    private final Map<Long, Student> students = new ConcurrentHashMap<>();

    @Override
    public Student save(Student student) {
        students.put(student.getId(), student);
        return student;
    }

    @Override
    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(students.get(id));
    }

    @Override
    public List<Student> findAll() {
        return students.values().stream()
                .sorted(Comparator.comparing(Student::getId))
                .toList();
    }
}
