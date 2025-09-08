package com.van.profile.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ProfileCreationRequest {
    private String userid;
    private String firstname;
    private String lastname;
    private LocalDate dob;
    private String city;
}
