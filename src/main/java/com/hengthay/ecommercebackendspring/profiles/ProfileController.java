package com.hengthay.ecommercebackendspring.profiles;

import com.hengthay.ecommercebackendspring.config.ErrorDto;
import com.hengthay.ecommercebackendspring.products.ProductAccessDeniedException;
import com.hengthay.ecommercebackendspring.products.ProductNotFoundException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.AccessDeniedException;
import java.time.Instant;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/profiles")
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<List<ProfileDto>> getAllProfiles() {
        return ResponseEntity.ok(profileService.getAllProfiles());
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileDto> getMyProfile() {
        return ResponseEntity.ok(profileService.getMyProfile());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileDto> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(profileService.getProfileById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileDto> createProfile(
            @Valid @ModelAttribute CreateProfileRequest request,
            @RequestPart(value = "avatarUrl", required = false) MultipartFile avatarUrl) {
        var createdProfile = profileService.createProfile(request, avatarUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProfile);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileDto> updateProfile(
            @PathVariable Long id,
            @Valid @ModelAttribute UpdateProfileRequest request,
            @RequestPart(value = "avatarUrl", required = false) MultipartFile avatar) throws AccessDeniedException {
        return ResponseEntity.ok(profileService.updateProfile(id, request, avatar));
    }

    @DeleteMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateProfile(@PathVariable Long id) {
        profileService.deactivateProfile(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<Void> reactivateProfile(@PathVariable Long id) {
        profileService.reactivateProfile(id);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(ProfileNotFoundException.class)
    public ResponseEntity<ErrorDto> handleProfileNotFoundException(ProfileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        new ErrorDto(
                                404,
                                ex.getMessage(),
                                null,
                                Instant.now()
                        )
                );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDto> handleProfileAccessDeniedException(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        new ErrorDto(
                                403,
                                ex.getMessage(),
                                null,
                                Instant.now()
                        )
                );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorDto> handleStateException(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)

                .body(
                        new ErrorDto(
                                404,
                                ex.getMessage(),
                                null,
                                Instant.now()
                        )
                );
    }
}
