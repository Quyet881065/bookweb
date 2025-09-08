package com.van.profile.controller;

import com.van.profile.dto.request.ProfileCreationRequest;
import com.van.profile.dto.response.UserProfileResponse;
import com.van.profile.service.UserImplService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class InternalUserProfileController {
    private final UserImplService userImplService;

    @PostMapping("/internal/users")
    UserProfileResponse createUser(@RequestBody ProfileCreationRequest request){
        return userImplService.createUserProfile(request);
    }
}
