package com.mostafashaban.civilcourt.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** A scheduled hearing for a case. */
@Entity
@Table(name = "hearing")
public class Hearing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private CourtCase courtCase;

    @Column(name = "hearing_date", nullable = false)
    private LocalDateTime hearingDate;

    @Column(nullable = false, length = 60)
    private String courtroom;

    @Column(length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scheduled_by_id", nullable = false)
    private AppUser scheduledBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Hearing() {
        // for JPA
    }

    public Hearing(CourtCase courtCase, LocalDateTime hearingDate, String courtroom, String notes,
                   AppUser scheduledBy, LocalDateTime createdAt) {
        this.courtCase = courtCase;
        this.hearingDate = hearingDate;
        this.courtroom = courtroom;
        this.notes = notes;
        this.scheduledBy = scheduledBy;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public CourtCase getCourtCase() {
        return courtCase;
    }

    public LocalDateTime getHearingDate() {
        return hearingDate;
    }

    public String getCourtroom() {
        return courtroom;
    }

    public String getNotes() {
        return notes;
    }

    public AppUser getScheduledBy() {
        return scheduledBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
