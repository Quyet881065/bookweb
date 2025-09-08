package com.van.profile.controller;

import com.van.profile.dto.request.ProfileCreationRequest;
import com.van.profile.dto.response.UserProfileResponse;
import com.van.profile.service.UserImplService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UserProfileController {
    private final UserImplService userImplService;

    @GetMapping("/users")
    List<UserProfileResponse> getAllUsers(){
        return userImplService.getAllProfile();
    }

    @GetMapping("/users/{profileId}")
    UserProfileResponse getProfile(@PathVariable String profileId){
        return userImplService.getProfile(profileId);
    }
}
