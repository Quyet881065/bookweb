package com.van.profile.dto.response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserProfileResponse {
    private String id;
    private String firstname;
    private String lastname;
    private LocalDate dob;
    private String city;
}
