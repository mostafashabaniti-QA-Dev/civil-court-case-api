package com.mostafashaban.civilcourt.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** The decision a judge records on a case. One per case. */
@Entity
@Table(name = "decision")
public class Decision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    private CourtCase courtCase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "judge_id", nullable = false)
    private AppUser judge;

    @Column(nullable = false, length = 2000)
    private String summary;

    @Column(name = "decided_at", nullable = false)
    private LocalDateTime decidedAt;

    protected Decision() {
        // for JPA
    }

    public Decision(CourtCase courtCase, AppUser judge, String summary, LocalDateTime decidedAt) {
        this.courtCase = courtCase;
        this.judge = judge;
        this.summary = summary;
        this.decidedAt = decidedAt;
    }

    public Long getId() {
        return id;
    }

    public CourtCase getCourtCase() {
        return courtCase;
    }

    public AppUser getJudge() {
        return judge;
    }

    public String getSummary() {
        return summary;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
}
