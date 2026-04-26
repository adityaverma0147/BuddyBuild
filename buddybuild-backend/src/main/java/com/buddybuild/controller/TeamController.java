package com.buddybuild.controller;

import com.buddybuild.dto.request.CreateTeamRequest;
import com.buddybuild.dto.request.TeamLinkRequest;
import com.buddybuild.dto.request.TeamTaskRequest;
import com.buddybuild.dto.request.UpdateTeamRequest;
import com.buddybuild.dto.response.ApiResponse;
import com.buddybuild.dto.response.TeamResponse;
import com.buddybuild.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    /** POST /api/teams — create a team (caller becomes leader) */
    @PostMapping
    public ResponseEntity<ApiResponse<TeamResponse>> createTeam(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateTeamRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Team created",
                teamService.createTeam(userDetails.getUsername(), request)));
    }

    /** GET /api/teams/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TeamResponse>> getTeam(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(teamService.getTeamById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TeamResponse>> updateTeam(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTeamRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Team updated",
                teamService.updateTeam(userDetails.getUsername(), id, request)));
    }

    /** GET /api/teams/open — all open teams */
    @GetMapping("/open")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getOpenTeams() {
        return ResponseEntity.ok(ApiResponse.success(teamService.getOpenTeams()));
    }

    /** GET /api/teams/search?keyword=react */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> searchTeams(
            @RequestParam String keyword) {
        return ResponseEntity.ok(ApiResponse.success(teamService.searchTeams(keyword)));
    }

    /** PATCH /api/teams/{id}/toggle-open — open/close team for applications */
    @PatchMapping("/{id}/toggle-open")
    public ResponseEntity<ApiResponse<TeamResponse>> toggleOpen(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success(
                teamService.toggleTeamOpen(userDetails.getUsername(), id)));
    }

    /** PATCH /api/teams/{id}/complete — mark project as completed */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<TeamResponse>> markCompleted(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Team marked as completed",
                teamService.markCompleted(userDetails.getUsername(), id)));
    }

    /** DELETE /api/teams/{teamId}/members/{memberId} — leader removes a member */
    @DeleteMapping("/{teamId}/members/{memberId}")
    public ResponseEntity<ApiResponse<TeamResponse>> removeMember(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long teamId,
            @PathVariable Long memberId) {

        return ResponseEntity.ok(ApiResponse.success("Member removed",
                teamService.removeMember(userDetails.getUsername(), teamId, memberId)));
    }

    /** DELETE /api/teams/leave — current user leaves their team */
    @DeleteMapping("/leave")
    public ResponseEntity<ApiResponse<Void>> leaveTeam(
            @AuthenticationPrincipal UserDetails userDetails) {

        teamService.leaveTeam(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Left team successfully", null));
    }

    @GetMapping("/{id}/links")
    public ResponseEntity<ApiResponse<List<TeamResponse.LinkSummary>>> getTeamLinks(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success(
                teamService.getTeamLinks(userDetails.getUsername(), id)));
    }

    @PostMapping("/{id}/links")
    public ResponseEntity<ApiResponse<TeamResponse.LinkSummary>> addTeamLink(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody TeamLinkRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Link added",
                teamService.addTeamLink(userDetails.getUsername(), id, request)));
    }

    @PutMapping("/{id}/links/{linkId}")
    public ResponseEntity<ApiResponse<TeamResponse.LinkSummary>> updateTeamLink(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @PathVariable Long linkId,
            @Valid @RequestBody TeamLinkRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Link updated",
                teamService.updateTeamLink(userDetails.getUsername(), id, linkId, request)));
    }

    @DeleteMapping("/{id}/links/{linkId}")
    public ResponseEntity<ApiResponse<Void>> deleteTeamLink(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @PathVariable Long linkId) {

        teamService.deleteTeamLink(userDetails.getUsername(), id, linkId);
        return ResponseEntity.ok(ApiResponse.success("Link deleted", null));
    }

    @GetMapping("/{id}/tasks")
    public ResponseEntity<ApiResponse<List<TeamResponse.TaskSummary>>> getTeamTasks(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success(
                teamService.getTeamTasks(userDetails.getUsername(), id)));
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<ApiResponse<TeamResponse.TaskSummary>> addTeamTask(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody TeamTaskRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Task added",
                teamService.addTeamTask(userDetails.getUsername(), id, request)));
    }

    @PatchMapping("/{id}/tasks/{taskId}")
    public ResponseEntity<ApiResponse<TeamResponse.TaskSummary>> updateTeamTask(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @PathVariable Long taskId,
            @RequestBody TeamTaskRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Task updated",
                teamService.updateTeamTask(userDetails.getUsername(), id, taskId, request)));
    }

    @DeleteMapping("/{id}/tasks/{taskId}")
    public ResponseEntity<ApiResponse<Void>> deleteTeamTask(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @PathVariable Long taskId) {

        teamService.deleteTeamTask(userDetails.getUsername(), id, taskId);
        return ResponseEntity.ok(ApiResponse.success("Task deleted", null));
    }
}
