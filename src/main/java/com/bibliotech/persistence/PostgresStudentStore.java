package com.bibliotech.persistence;

import com.bibliotech.model.Student;
import com.bibliotech.repository.StudentStore;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Implementación de StudentStore sobre PostgreSQL (perfil "postgres"). */
@Repository
@Profile("postgres")
public class PostgresStudentStore implements StudentStore {

    private final StudentJpaRepository jpa;

    public PostgresStudentStore(StudentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Student save(Student student) {
        jpa.save(new StudentEntity(student.getId(), student.getName(), student.isSuspended()));
        return student;
    }

    @Override
    public Optional<Student> findById(Long id) {
        return jpa.findById(id).map(PostgresStudentStore::toDomain);
    }

    @Override
    public List<Student> findAll() {
        return jpa.findAll(Sort.by("id")).stream().map(PostgresStudentStore::toDomain).toList();
    }

    private static Student toDomain(StudentEntity e) {
        return new Student(e.getId(), e.getName(), e.isSuspended());
    }
}
