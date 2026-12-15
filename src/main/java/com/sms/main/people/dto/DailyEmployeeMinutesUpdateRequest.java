package com.sms.main.people.dto;

import java.time.LocalDate;

public record DailyEmployeeMinutesUpdateRequest(
        Long userId,
        LocalDate date,
        String day,
        Integer minutes) {
}
