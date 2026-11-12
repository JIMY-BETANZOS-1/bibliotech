package com.bibliotech.service;

import com.bibliotech.model.Book;
import com.bibliotech.model.Loan;
import com.bibliotech.model.Student;
import com.bibliotech.repository.BookStore;
import com.bibliotech.repository.LoanStore;
import com.bibliotech.repository.StudentStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class LoanService {

    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int LOAN_DAYS = 14;

    private final StudentStore students;
    private final BookStore books;
    private final LoanStore loans;

    public LoanService(StudentStore students, BookStore books, LoanStore loans) {
        this.students = students;
        this.books = books;
        this.loans = loans;
    }

    @Transactional
    public Loan requestLoan(Long studentId, Long bookId) {
        Student student = students.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("Estudiante no encontrado"));
        Book book = books.findById(bookId)
                .orElseThrow(() -> new BusinessRuleException("Libro no encontrado"));

        if (student.isSuspended()) {
            throw new BusinessRuleException("El estudiante está suspendido y no puede solicitar préstamos");
        }
        if (loans.countActiveByStudent(student.getId()) >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException("El estudiante alcanzó el límite de préstamos activos");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("No hay ejemplares disponibles del libro");
        }

        book.decreaseCopies();
        books.save(book); // necesario con PostgreSQL: persiste el ejemplar descontado
        LocalDate today = LocalDate.now();
        return loans.save(new Loan(student.getId(), book.getId(), today, today.plusDays(LOAN_DAYS)));
    }
}
