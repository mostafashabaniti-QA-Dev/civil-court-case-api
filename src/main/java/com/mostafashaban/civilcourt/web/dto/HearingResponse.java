package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.Hearing;

import java.time.LocalDateTime;

public record HearingResponse(Long id, LocalDateTime hearingDate, String courtroom,
                              String notes, String scheduledBy) {

    public static HearingResponse from(Hearing hearing) {
        return new HearingResponse(hearing.getId(), hearing.getHearingDate(), hearing.getCourtroom(),
                hearing.getNotes(), hearing.getScheduledBy().getUsername());
    }
}
