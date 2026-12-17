package com.hris.shared.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConstantsTest {

    @Test
    void testGetters() {
        Constants constants = new Constants(
                "Test App",
                "https://test.example.com",
                "admin@test.example.com"
        );

        assertEquals("Test App", constants.getAppName());
        assertEquals("https://test.example.com", constants.getDomainName());
        assertEquals("admin@test.example.com", constants.getOfficialEmail());
    }
}
