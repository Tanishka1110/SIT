package com.sushant.sitapi;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@DisplayName("SitApiApplication context loads")
class SitApiApplicationTest {

    @Test
    @DisplayName("Spring application context loads without errors")
    void contextLoads() {
        // Verifies that the Spring context starts successfully with all beans wired
    }
}
