package com.bibliotech.repository;

import com.bibliotech.model.Loan;

import java.util.List;

/** Contrato de almacenamiento de préstamos (memoria o PostgreSQL). */
public interface LoanStore {

    Loan save(Loan loan);

    List<Loan> findActiveByStudent(Long studentId);

    long countActiveByStudent(Long studentId);

    List<Loan> findAll();
}
