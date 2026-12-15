package com.sms.main.shared.util;

import com.sms.main.students.entity.Student;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Constants {

    private final String appName;

    private final String domainName;

    private final String officialEmail;

    public Constants(
            @Value("${app.name:St. Cyr Academy - Student Management System}") String appName,
            @Value("${app.domain-name:https://stcyracademy.cloud}") String domainName,
            @Value("${app.official-email:stcyr1972admin@gmail.com}") String officialEmail) {
        this.appName = appName;
        this.domainName = domainName;
        this.officialEmail = officialEmail;
    }

    public String getAppName() {
        return appName;
    }

    public String getDomainName() {
        return domainName;
    }

    public String getOfficialEmail() {
        return officialEmail;
    }
}