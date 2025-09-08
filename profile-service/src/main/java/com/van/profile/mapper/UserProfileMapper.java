package com.van.profile.mapper;

import com.van.profile.dto.request.ProfileCreationRequest;
import com.van.profile.dto.response.UserProfileResponse;
import com.van.profile.entity.UserProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {
    UserProfile toUserProfile(ProfileCreationRequest request);
    UserProfileResponse toUserProfileResponse(UserProfile entity);
}
