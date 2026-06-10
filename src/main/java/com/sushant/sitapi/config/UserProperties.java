package com.sushant.sitapi.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds {@code app.user.*} properties from application.properties.
 * All user-identifying fields are configurable at deployment time.
 */
@Component
@ConfigurationProperties(prefix = "app.user")
@Getter
@Setter
public class UserProperties {

    /** Full name, e.g. "Sushant Kumar Yadav" */
    private String fullName;

    /** Contact email */
    private String email;

    /** Institution roll number */
    private String rollNumber;

    /**
     * Date-of-birth as a DDMMYYYY string, used to construct the user_id.
     * Example: "17091999"
     */
    private String dob;

    /**
     * Derives the user_id in the format {@code fullname_ddmmyyyy} (lowercase,
     * spaces replaced with underscores).
     *
     * @return formatted user id
     */
    public String getUserId() {
        String normalized = fullName.toLowerCase().replace(" ", "_");
        return normalized + "_" + dob;
    }
}
