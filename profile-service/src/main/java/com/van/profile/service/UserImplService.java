package com.van.profile.service;

import com.van.profile.dto.request.ProfileCreationRequest;
import com.van.profile.dto.response.UserProfileResponse;
import com.van.profile.entity.UserProfile;
import com.van.profile.mapper.UserProfileMapper;
import com.van.profile.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserImplService {
    private final UserProfileRepository userProfileRepository;
    private final UserProfileMapper userProfileMapper;

    public UserProfileResponse createUserProfile(ProfileCreationRequest request){
        UserProfile userProfile = userProfileMapper.toUserProfile(request);
         UserProfile newUser = userProfileRepository.save(userProfile);
         return userProfileMapper.toUserProfileResponse(newUser);
    }

    public UserProfileResponse getProfile(String id){
        UserProfile userProfile = userProfileRepository.findByUserid(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserProfileResponse> getAllProfile(){
        List<UserProfile> userProfile = userProfileRepository.findAll();
        List<UserProfileResponse> userProfileResponses = new ArrayList<>();

        for(UserProfile user : userProfile){
            UserProfileResponse userProfileResponse = new UserProfileResponse();
            userProfileResponse.setId(user.getId());
            userProfileResponse.setCity(user.getCity());
            userProfileResponse.setDob(user.getDob());
            userProfileResponse.setLastname(user.getLastname());
            userProfileResponse.setFirstname(user.getFirstname());
            userProfileResponses.add(userProfileResponse);
        }
        return userProfileResponses;
    }
}
