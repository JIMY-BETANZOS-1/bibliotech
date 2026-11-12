package com.bibliotech.controller;

import com.bibliotech.model.Book;
import com.bibliotech.model.Loan;
import com.bibliotech.model.Student;
import com.bibliotech.repository.BookStore;
import com.bibliotech.repository.LoanStore;
import com.bibliotech.repository.StudentStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Consultas que usa el frontend Angular: estudiantes, catálogo y préstamos. */
@RestController
@RequestMapping("/api")
public class CatalogController {

    private final StudentStore students;
    private final BookStore books;
    private final LoanStore loans;

    public CatalogController(StudentStore students, BookStore books, LoanStore loans) {
        this.students = students;
        this.books = books;
        this.loans = loans;
    }

    @GetMapping("/students")
    public List<Student> listStudents() {
        return students.findAll();
    }

    @GetMapping("/books")
    public List<Book> listBooks() {
        return books.findAll();
    }

    @GetMapping("/loans")
    public List<Loan> listLoans() {
        return loans.findAll();
    }
}
