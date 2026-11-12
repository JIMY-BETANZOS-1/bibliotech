package com.bibliotech.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanJpaRepository extends JpaRepository<LoanEntity, Long> {

    List<LoanEntity> findByStudentIdAndReturnedFalse(Long studentId);

    long countByStudentIdAndReturnedFalse(Long studentId);
}
