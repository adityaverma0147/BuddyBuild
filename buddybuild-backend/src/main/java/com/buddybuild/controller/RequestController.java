package com.buddybuild.controller;

import com.buddybuild.dto.request.JoinRequestDTO;
import com.buddybuild.dto.response.ApiResponse;
import com.buddybuild.dto.response.RequestResponse;
import com.buddybuild.service.RequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {

    private final RequestService requestService;

    /** POST /api/requests — student sends a join request */
    @PostMapping
    public ResponseEntity<ApiResponse<RequestResponse>> sendRequest(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody JoinRequestDTO dto) {

        return ResponseEntity.ok(ApiResponse.success("Request sent",
                requestService.sendRequest(userDetails.getUsername(), dto)));
    }

    /** PATCH /api/requests/{id}/accept */
    @PatchMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<RequestResponse>> acceptRequest(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Request accepted",
                requestService.handleRequest(userDetails.getUsername(), id, true)));
    }

    /** PATCH /api/requests/{id}/reject */
    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RequestResponse>> rejectRequest(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Request rejected",
                requestService.handleRequest(userDetails.getUsername(), id, false)));
    }

    /** GET /api/requests/team/{teamId} — leader views pending requests */
    @GetMapping("/team/{teamId}")
    public ResponseEntity<ApiResponse<List<RequestResponse>>> getTeamRequests(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long teamId) {

        return ResponseEntity.ok(ApiResponse.success(
                requestService.getPendingRequestsForTeam(userDetails.getUsername(), teamId)));
    }

    /** GET /api/requests/mine — student views their own requests */
    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<RequestResponse>>> getMyRequests(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                requestService.getMyRequests(userDetails.getUsername())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelRequest(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        requestService.cancelRequest(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success("Request cancelled", null));
    }
}
