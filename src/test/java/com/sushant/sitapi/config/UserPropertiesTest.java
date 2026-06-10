package com.sushant.sitapi.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test ensuring {@link UserProperties} is correctly
 * bound from application.properties.
 */
@SpringBootTest
@DisplayName("UserProperties binding")
class UserPropertiesTest {

    @Autowired
    private UserProperties userProperties;

    @Test
    @DisplayName("user_id is generated as fullname_dob (lowercase, underscores)")
    void userId_isGeneratedCorrectly() {
        String userId = userProperties.getUserId();
        assertThat(userId).matches("[a-z_]+_\\d{8}");
    }

    @Test
    @DisplayName("email is not blank")
    void email_isNotBlank() {
        assertThat(userProperties.getEmail()).isNotBlank();
    }

    @Test
    @DisplayName("roll number is not blank")
    void rollNumber_isNotBlank() {
        assertThat(userProperties.getRollNumber()).isNotBlank();
    }

    @Test
    @DisplayName("fullName is not blank")
    void fullName_isNotBlank() {
        assertThat(userProperties.getFullName()).isNotBlank();
    }

    @Test
    @DisplayName("getUserId converts spaces to underscores and lowercases")
    void getUserId_spacesConvertedToUnderscores() {
        UserProperties props = new UserProperties();
        props.setFullName("John Doe");
        props.setDob("17091999");
        assertThat(props.getUserId()).isEqualTo("john_doe_17091999");
    }
}
