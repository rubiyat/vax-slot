package com.vaxslot.user;

import com.vaxslot.common.ApiResponse;
import com.vaxslot.security.UserPrincipal;
import com.vaxslot.user.dto.DependentRequest;
import com.vaxslot.user.dto.DependentResponse;
import com.vaxslot.user.dto.UserProfileResponse;
import com.vaxslot.user.dto.UserUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User / Patient Profile", description = "Endpoints for Profile management and Dependents")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        UserProfileResponse profile = userService.getUserProfile(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody UserUpdateRequest request) {
        UserProfileResponse profile = userService.updateUserProfile(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(profile, "Profile updated successfully"));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Soft delete current user account")
    public ResponseEntity<ApiResponse<Void>> deleteMyAccount(@AuthenticationPrincipal UserPrincipal principal) {
        userService.softDeleteUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Account deactivated successfully"));
    }

    @GetMapping("/me/dependents")
    @Operation(summary = "List all dependents under authenticated user")
    public ResponseEntity<ApiResponse<List<DependentResponse>>> getMyDependents(@AuthenticationPrincipal UserPrincipal principal) {
        List<DependentResponse> dependents = userService.getDependents(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(dependents));
    }

    @PostMapping("/me/dependents")
    @Operation(summary = "Add a dependent under authenticated user account")
    public ResponseEntity<ApiResponse<DependentResponse>> addDependent(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody DependentRequest request) {
        DependentResponse response = userService.addDependent(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Dependent added successfully"));
    }

    @PutMapping("/me/dependents/{id}")
    @Operation(summary = "Update details of a dependent")
    public ResponseEntity<ApiResponse<DependentResponse>> updateDependent(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody DependentRequest request) {
        DependentResponse response = userService.updateDependent(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Dependent updated successfully"));
    }

    @DeleteMapping("/me/dependents/{id}")
    @Operation(summary = "Remove a dependent")
    public ResponseEntity<ApiResponse<Void>> deleteDependent(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        userService.deleteDependent(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Dependent removed successfully"));
    }
}
