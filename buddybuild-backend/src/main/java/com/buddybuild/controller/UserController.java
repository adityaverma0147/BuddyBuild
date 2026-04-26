package com.buddybuild.controller;

import com.buddybuild.dto.request.AddSkillRequest;
import com.buddybuild.dto.request.ProjectHistoryRequest;
import com.buddybuild.dto.request.UpdateProfileRequest;
import com.buddybuild.dto.response.ApiResponse;
import com.buddybuild.dto.response.ProjectHistoryResponse;
import com.buddybuild.dto.response.UserResponse;
import com.buddybuild.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** GET /api/users/me — current logged-in user's profile */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                userService.getProfile(userDetails.getUsername())));
    }

    /** GET /api/users/{id} — any user's public profile */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    /** GET /api/users — all users (admin only) */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers()));
    }

    /** PUT /api/users/me — update bio, name, profile picture */
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateProfileRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Profile updated",
                userService.updateProfile(userDetails.getUsername(), request)));
    }

    /** POST /api/users/me/skills — add a skill */
    @PostMapping("/me/skills")
    public ResponseEntity<ApiResponse<UserResponse>> addSkill(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddSkillRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Skill added",
                userService.addSkill(userDetails.getUsername(), request)));
    }

    /** DELETE /api/users/me/skills/{skillId} — remove a skill */
    @DeleteMapping("/me/skills/{skillId}")
    public ResponseEntity<ApiResponse<UserResponse>> removeSkill(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long skillId) {

        return ResponseEntity.ok(ApiResponse.success("Skill removed",
                userService.removeSkill(userDetails.getUsername(), skillId)));
    }

    @GetMapping("/me/projects")
    public ResponseEntity<ApiResponse<List<ProjectHistoryResponse>>> getMyProjects(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                userService.getProjectHistory(userDetails.getUsername())));
    }

    @PostMapping("/me/projects")
    public ResponseEntity<ApiResponse<ProjectHistoryResponse>> addProject(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ProjectHistoryRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Project added",
                userService.addProjectHistory(userDetails.getUsername(), request)));
    }

    @PutMapping("/me/projects/{projectId}")
    public ResponseEntity<ApiResponse<ProjectHistoryResponse>> updateProject(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectHistoryRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Project updated",
                userService.updateProjectHistory(userDetails.getUsername(), projectId, request)));
    }

    @DeleteMapping("/me/projects/{projectId}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long projectId) {

        userService.deleteProjectHistory(userDetails.getUsername(), projectId);
        return ResponseEntity.ok(ApiResponse.success("Project deleted", null));
    }
}
