package com.mostafashaban.civilcourt.repository;

import com.mostafashaban.civilcourt.domain.Hearing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HearingRepository extends JpaRepository<Hearing, Long> {

    List<Hearing> findByCourtCaseIdOrderByHearingDateAsc(Long caseId);
}
