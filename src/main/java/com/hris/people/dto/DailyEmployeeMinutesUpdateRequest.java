package com.hris.people.dto;

import java.time.LocalDate;

public record DailyEmployeeMinutesUpdateRequest(
        Long userId,
        LocalDate date,
        String day,
        Integer minutes) {

}