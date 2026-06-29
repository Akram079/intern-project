package com.rentbd.housing_platform.controller;

import com.rentbd.housing_platform.dto.request.UpdateProfileRequest;
import com.rentbd.housing_platform.dto.response.UserResponse;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(profileService.getProfile(currentUser));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(profileService.updateProfile(request, currentUser));
    }
}