package com.sms.main.academics.entity;

import com.sms.main.shared.entity.Section;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SummaryOfGrade {


    private String studentNumber;

    private String firstName;

    private String middleName;

    private String lastName;

    private Level level;

    private Section section;

    private String gender;

    private String gmrc;

    private String english;

    private String filipino;

    private String math;

    private String science;

    private String ap;

    private String hele;

    private String mapeh;

    private String computer;

}