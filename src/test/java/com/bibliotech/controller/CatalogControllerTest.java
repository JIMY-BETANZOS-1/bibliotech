package com.bibliotech.controller;

import com.bibliotech.model.Book;
import com.bibliotech.model.Student;
import com.bibliotech.repository.BookRepository;
import com.bibliotech.repository.LoanRepository;
import com.bibliotech.repository.StudentRepository;
import com.bibliotech.service.LoanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogControllerTest {

    private StudentRepository students;
    private BookRepository books;
    private LoanRepository loans;
    private CatalogController controller;

    @BeforeEach
    void setUp() {
        students = new StudentRepository();
        books = new BookRepository();
        loans = new LoanRepository();
        controller = new CatalogController(students, books, loans);
    }

    @Test
    void listaEstudiantesYLibrosOrdenadosPorId() {
        students.save(new Student(2L, "Luis Quispe", true));
        students.save(new Student(1L, "Ana Torres"));
        books.save(new Book(3L, "Bases de Datos", 5));
        books.save(new Book(1L, "Ingeniería de Software", 2));

        assertEquals(1L, controller.listStudents().get(0).getId());
        assertEquals(2, controller.listStudents().size());
        assertEquals(1L, controller.listBooks().get(0).getId());
        assertEquals(2, controller.listBooks().size());
    }

    @Test
    void listaPrestamosRegistrados() {
        students.save(new Student(1L, "Ana Torres"));
        books.save(new Book(10L, "Bases de Datos", 2));
        assertTrue(controller.listLoans().isEmpty());

        new LoanService(students, books, loans).requestLoan(1L, 10L);

        assertEquals(1, controller.listLoans().size());
    }
}
