package com.bibliotech.repository;

import com.bibliotech.model.Student;

import java.util.List;
import java.util.Optional;

/** Contrato de almacenamiento de estudiantes (memoria o PostgreSQL). */
public interface StudentStore {

    Student save(Student student);

    Optional<Student> findById(Long id);

    List<Student> findAll();
}
