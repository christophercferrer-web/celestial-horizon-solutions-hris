package com.sms.main.people.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

// Request body for POST /api/employee-details: the user ids selected in the
// Add Employee picker on employees-list.html.
@Getter
@Setter
public class EmployeeAddRequestDTO {

    private List<Long> userIds;
}
