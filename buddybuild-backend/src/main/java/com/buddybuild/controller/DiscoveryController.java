package com.buddybuild.controller;

import com.buddybuild.dto.response.ApiResponse;
import com.buddybuild.dto.response.TeamResponse;
import com.buddybuild.dto.response.UserResponse;
import com.buddybuild.service.DiscoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/discovery")
@RequiredArgsConstructor
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    /**
     * GET /api/discovery/students
     * Returns students who are not yet in any team.
     * Useful for leaders looking for teammates.
     */
    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAvailableStudents(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                discoveryService.findAvailableStudents(userDetails.getUsername())));
    }

    /**
     * GET /api/discovery/students/skill?name=React
     * Returns students who have a specific skill.
     */
    @GetMapping("/students/skill")
    public ResponseEntity<ApiResponse<List<UserResponse>>> findBySkill(
            @RequestParam String name) {

        return ResponseEntity.ok(ApiResponse.success(
                discoveryService.findStudentsBySkill(name)));
    }

    /**
     * GET /api/discovery/teams
     * Returns all open teams accepting members.
     */
    @GetMapping("/teams")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getOpenTeams() {
        return ResponseEntity.ok(ApiResponse.success(discoveryService.findOpenTeams()));
    }

    /**
     * GET /api/discovery/teams/search?keyword=machine+learning
     * Search teams by name or tech stack.
     */
    @GetMapping("/teams/search")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> searchTeams(
            @RequestParam String keyword) {

        return ResponseEntity.ok(ApiResponse.success(discoveryService.searchTeams(keyword)));
    }
}
