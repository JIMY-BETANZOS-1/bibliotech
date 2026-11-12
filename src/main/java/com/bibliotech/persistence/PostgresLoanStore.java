package com.bibliotech.persistence;

import com.bibliotech.model.Loan;
import com.bibliotech.repository.LoanStore;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Implementación de LoanStore sobre PostgreSQL (perfil "postgres"). */
@Repository
@Profile("postgres")
public class PostgresLoanStore implements LoanStore {

    private final LoanJpaRepository jpa;

    public PostgresLoanStore(LoanJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Loan save(Loan loan) {
        LoanEntity saved = jpa.save(new LoanEntity(loan.getId(), loan.getStudentId(), loan.getBookId(),
                loan.getLoanDate(), loan.getDueDate(), loan.isReturned()));
        loan.setId(saved.getId());
        return loan;
    }

    @Override
    public List<Loan> findActiveByStudent(Long studentId) {
        return jpa.findByStudentIdAndReturnedFalse(studentId).stream()
                .map(PostgresLoanStore::toDomain)
                .toList();
    }

    @Override
    public long countActiveByStudent(Long studentId) {
        return jpa.countByStudentIdAndReturnedFalse(studentId);
    }

    @Override
    public List<Loan> findAll() {
        return jpa.findAll(Sort.by("id")).stream().map(PostgresLoanStore::toDomain).toList();
    }

    private static Loan toDomain(LoanEntity e) {
        Loan loan = new Loan(e.getStudentId(), e.getBookId(), e.getLoanDate(), e.getDueDate());
        loan.setId(e.getId());
        if (e.isReturned()) {
            loan.markReturned();
        }
        return loan;
    }
}
