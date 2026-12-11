package com.mostafashaban.civilcourt.repository;

import com.mostafashaban.civilcourt.domain.Decision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DecisionRepository extends JpaRepository<Decision, Long> {

    Optional<Decision> findByCourtCaseId(Long caseId);

    boolean existsByCourtCaseId(Long caseId);
}
