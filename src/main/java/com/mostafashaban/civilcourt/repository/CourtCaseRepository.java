package com.mostafashaban.civilcourt.repository;

import com.mostafashaban.civilcourt.domain.CourtCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CourtCaseRepository extends JpaRepository<CourtCase, Long> {

    @Query(value = "SELECT nextval('case_number_seq')", nativeQuery = true)
    Long nextCaseNumberValue();

    List<CourtCase> findByCreatedByIdOrderByCreatedAtDesc(Long createdById);

    List<CourtCase> findByAssignedJudgeIdOrderByCreatedAtDesc(Long assignedJudgeId);

    List<CourtCase> findAllByOrderByCreatedAtDesc();

    Optional<CourtCase> findByCaseNumber(String caseNumber);
}
