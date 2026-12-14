package com.hengthay.ecommercebackendspring.profiles;

import com.hengthay.ecommercebackendspring.auth.AuthService;
import com.hengthay.ecommercebackendspring.products.ProductNotFoundException;
import com.hengthay.ecommercebackendspring.services.FileStorageService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.AccessDeniedException;
import java.util.List;

@Service
@AllArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final ProfileMapper profileMapper;
    private final AuthService authService;
    private final FileStorageService fileStorageService;

    public List<ProfileDto> getAllProfiles() {
        var profiles = profileRepository.findAll()
                .stream()
                .map(profileMapper::toDto)
                .toList();

        if(profiles.isEmpty()) {
            throw new ProfileNotFoundException("Profile not found.");
        }

        return profiles;
    }

    public ProfileDto getMyProfile() {
        var user = authService.getCurrentUser();

        var profiles = profileRepository.findProfileByUserId(user.getId()).orElse(null);

        if(profiles == null) {
            throw new ProfileNotFoundException("Profile not found.");
        }

        return profileMapper.toDto(profiles);
    }

    public ProfileDto getProfileById(Long id) {
        var profiles = profileRepository.findById(id).orElse(null);

        if(profiles == null) {
            throw new ProfileNotFoundException("Profile not found.");
        }

        return profileMapper.toDto(profiles);
    }

    @Transactional
    public ProfileDto createProfile(
            CreateProfileRequest request, MultipartFile avatarUrl) {
        var user = authService.getCurrentUser();

        if (profileRepository.findProfileByUserId(user.getId()).isPresent()) {
            throw new IllegalStateException("Profile already exists for this user.");
        }

        var profileEntity = profileMapper.toEntity(request);
        profileEntity.setUser(user);

        if(avatarUrl != null && !avatarUrl.isEmpty()) {
            String imagePath = fileStorageService.storeImageFile(avatarUrl, "profiles");
            profileEntity.setAvatarUrl(imagePath);
        }

        profileRepository.save(profileEntity);
        return profileMapper.toDto(profileEntity);
    }

    @Transactional
    public ProfileDto updateProfile(
            Long id,
            UpdateProfileRequest request,
            MultipartFile avatarUrl) throws AccessDeniedException {

        var user = authService.getCurrentUser();

        var profile = profileRepository.findById(id).orElseThrow(
                () -> new ProfileNotFoundException("Profile not found")
        );

        if (profile.getUser() == null || !profile.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You don't have permission to update this profile.");
        }

        if(avatarUrl != null && !avatarUrl.isEmpty()) {
            String oldAvatarUrl = profile.getAvatarUrl();
            String newImagePath = fileStorageService.storeImageFile(avatarUrl, "profiles");
            profile.setAvatarUrl(newImagePath);

            if (oldAvatarUrl != null && !oldAvatarUrl.isBlank()) {
                fileStorageService.deleteFile(oldAvatarUrl);
            }
        }

        profileMapper.update(request, profile);
        profile.setUser(user);
        profileRepository.save(profile);

        return profileMapper.toDto(profile);
    }

    public void deactivateProfile(Long id) {
        var profile = profileRepository.findById(id).orElseThrow(
                () -> new ProfileNotFoundException("Profile not found.")
        );

        profile.setActive(false);
        profileRepository.save(profile);
    }

    public void reactivateProfile(Long id) {
        var profile = profileRepository.findById(id).orElseThrow(
                () -> new ProfileNotFoundException("Profile not found.")
        );

        profile.setActive(true);
        profileRepository.save(profile);
    }
}
