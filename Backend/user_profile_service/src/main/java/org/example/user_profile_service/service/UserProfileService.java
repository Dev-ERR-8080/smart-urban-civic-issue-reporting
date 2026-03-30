package org.example.user_profile_service.service;

import org.example.user_profile_service.expectionHandler.ApplicationExceptions;
import org.example.user_profile_service.model.UserProfile;
import org.example.user_profile_service.repository.UserProfileRepository;
import org.springframework.stereotype.Service;


@Service
public class UserProfileService {

    private final UserProfileRepository userRepository;

    public UserProfileService(UserProfileRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserProfile getUserProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationExceptions.UserNotFound("Profile not found"));
    }

    public Boolean getStatusOfUserProfile(Long userId){
        UserProfile currentUser= userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationExceptions.UserNotFound("Profile not found"));
        return currentUser.isProfileComplete();
    }
}
