package org.example.user_profile_service.controller;

import org.example.user_profile_service.model.Authority;
import org.example.user_profile_service.model.DTO.AuthorityResponse;
import org.example.user_profile_service.service.AuthorityProfileService;
import org.example.user_profile_service.service.UserProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/internal")
public class InternalUserClientController {

    private final UserProfileService userProfileService;
    private final AuthorityProfileService authorityProfileService;

    public InternalUserClientController(UserProfileService userProfileService, AuthorityProfileService authorityProfileService) {
        this.userProfileService = userProfileService;
        this.authorityProfileService = authorityProfileService;
    }

    @GetMapping("/users/{userId}/profileStatus")
    public Boolean getStatusOfUserProfile(@PathVariable("userId") Long userId) {
        System.out.println("user controller hit with userId: "+userId+"for current profile status");
        return userProfileService.getStatusOfUserProfile(userId);
    }

    @GetMapping("/authorities/ward/{wardId}")
    public List<AuthorityResponse> getAuthoritiesByWard(@PathVariable String wardId) {
        // return ward member, engineer, workers
        return authorityProfileService.getByWard(wardId);
    }

    @GetMapping("/authorities/supervisor/{wardId}")
    public Authority getSupervisorByAuthorityId(@PathVariable Long authorityId) {
        // return ward member, engineer, workers
        return authorityProfileService.findSupervisor(authorityId);
    }


}
