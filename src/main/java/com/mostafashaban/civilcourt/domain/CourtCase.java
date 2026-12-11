package com.mostafashaban.civilcourt.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** A civil case file. */
@Entity
@Table(name = "court_case")
public class CourtCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_number", nullable = false, unique = true, length = 30)
    private String caseNumber;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(name = "plaintiff_name", nullable = false, length = 120)
    private String plaintiffName;

    @Column(name = "defendant_name", nullable = false, length = 120)
    private String defendantName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CaseStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_judge_id")
    private AppUser assignedJudge;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private AppUser createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected CourtCase() {
        // for JPA
    }

    public CourtCase(String caseNumber, String subject, String plaintiffName, String defendantName,
                     CaseStatus status, AppUser createdBy, LocalDateTime createdAt) {
        this.caseNumber = caseNumber;
        this.subject = subject;
        this.plaintiffName = plaintiffName;
        this.defendantName = defendantName;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getCaseNumber() {
        return caseNumber;
    }

    public String getSubject() {
        return subject;
    }

    public String getPlaintiffName() {
        return plaintiffName;
    }

    public String getDefendantName() {
        return defendantName;
    }

    public CaseStatus getStatus() {
        return status;
    }

    public void setStatus(CaseStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public AppUser getAssignedJudge() {
        return assignedJudge;
    }

    public void setAssignedJudge(AppUser assignedJudge) {
        this.assignedJudge = assignedJudge;
        this.updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public AppUser getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
