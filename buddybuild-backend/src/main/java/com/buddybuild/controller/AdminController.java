package com.buddybuild.controller;

import com.buddybuild.dto.response.*;
import com.buddybuild.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUsers()));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUser(id)));
    }

    @PatchMapping("/users/{id}/unlock")
    public ResponseEntity<ApiResponse<UserResponse>> unlockUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("User unlocked", adminService.unlockUser(id)));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        adminService.softDeleteUser(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }

    @GetMapping("/teams")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getTeams() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getTeams()));
    }

    @PatchMapping("/teams/{id}/toggle-open")
    public ResponseEntity<ApiResponse<TeamResponse>> toggleTeamOpen(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Team open state updated", adminService.toggleTeamOpen(id)));
    }

    @PatchMapping("/teams/{id}/complete")
    public ResponseEntity<ApiResponse<TeamResponse>> completeTeam(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Team completed", adminService.completeTeam(id)));
    }

    @DeleteMapping("/teams/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTeam(@PathVariable Long id) {
        adminService.deleteTeam(id);
        return ResponseEntity.ok(ApiResponse.success("Team deleted", null));
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<List<RequestResponse>>> getRequests() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getRequests()));
    }

    @DeleteMapping("/requests/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRequest(@PathVariable Long id) {
        adminService.deleteRequest(id);
        return ResponseEntity.ok(ApiResponse.success("Request deleted", null));
    }

    @GetMapping("/ratings")
    public ResponseEntity<ApiResponse<List<RatingResponse>>> getRatings() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getRatings()));
    }

    @DeleteMapping("/ratings/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRating(@PathVariable Long id) {
        adminService.deleteRating(id);
        return ResponseEntity.ok(ApiResponse.success("Rating deleted", null));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSkills() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getSkills()));
    }

    @DeleteMapping("/skills/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(@PathVariable Long id) {
        adminService.deleteSkill(id);
        return ResponseEntity.ok(ApiResponse.success("Skill deleted", null));
    }

    @GetMapping("/projects")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getProjects() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getProjects()));
    }

    @DeleteMapping("/projects/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Long id) {
        adminService.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.success("Project deleted", null));
    }
}
