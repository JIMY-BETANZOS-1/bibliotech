package com.bibliotech.repository;

import com.bibliotech.model.Loan;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Almacenamiento en memoria: se usa en las pruebas y cuando no está activo el perfil "postgres". */
@Repository
@Profile("!postgres")
public class LoanRepository implements LoanStore {

    private final Map<Long, Loan> loans = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Loan save(Loan loan) {
        if (loan.getId() == null) {
            loan.setId(sequence.incrementAndGet());
        }
        loans.put(loan.getId(), loan);
        return loan;
    }

    @Override
    public List<Loan> findActiveByStudent(Long studentId) {
        return loans.values().stream()
                .filter(l -> l.getStudentId().equals(studentId) && !l.isReturned())
                .toList();
    }

    @Override
    public long countActiveByStudent(Long studentId) {
        return findActiveByStudent(studentId).size();
    }

    @Override
    public List<Loan> findAll() {
        return loans.values().stream()
                .sorted(Comparator.comparing(Loan::getId))
                .toList();
    }
}
