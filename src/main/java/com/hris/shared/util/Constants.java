package com.hris.shared.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Constants {

    private final String appName;

    private final String domainName;

    private final String officialEmail;

    public Constants(
            @Value("${app.name:Celestial Horizon Solutions - Human Resource Information System}") String appName,
            @Value("${app.domain-name:https://celestialhorizon.solutions}") String domainName,
            @Value("${app.official-email:celestialhorizonsolutions@gmail.com}") String officialEmail) {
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