package com.hris.academics.dto;

import com.hris.academics.entity.Teacher;
import com.hris.governance.entity.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherWithUserDTO {

    private Long id;
    private String employeeNumber;
    private String email;
    private String status;
    private String advisoryLevel;
    private String advisorySection;

    // user fields
    private String firstName;
    private String lastName;
    private String gender;

    public TeacherWithUserDTO(Teacher teacher, User user) {
        this.id = teacher.getId();
        this.employeeNumber = teacher.getEmployeeNumber();
        this.email = user.getEmail();
        this.status = teacher.getStatus().name();
        this.advisoryLevel = teacher.getAdvisoryLevel();
        this.advisorySection = teacher.getAdvisorySection();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.gender = user.getGender();
    }

}