package com.timecore.modules.profile;

import com.timecore.common.result.Result;
import com.timecore.modules.profile.model.ProfileDTO;
import com.timecore.modules.profile.model.UpdateProfileRequest;
import com.timecore.modules.profile.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public Result<ProfileDTO> getProfile() {
        return Result.success(profileService.getProfile());
    }

    @PutMapping
    public Result<ProfileDTO> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return Result.success(profileService.updateProfile(request));
    }
}
