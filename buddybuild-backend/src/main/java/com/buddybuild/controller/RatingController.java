package com.buddybuild.controller;

import com.buddybuild.dto.request.RatingRequest;
import com.buddybuild.dto.response.ApiResponse;
import com.buddybuild.dto.response.RatingResponse;
import com.buddybuild.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    /** POST /api/ratings — submit a rating for a teammate */
    @PostMapping
    public ResponseEntity<ApiResponse<RatingResponse>> submitRating(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody RatingRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Rating submitted",
                ratingService.submitRating(userDetails.getUsername(), request)));
    }

    /** GET /api/ratings/user/{userId} — get all ratings received by a user */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<RatingResponse>>> getRatingsForUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(ApiResponse.success(ratingService.getRatingsForUser(userId)));
    }

    /** GET /api/ratings/user/{userId}/average — get average rating score */
    @GetMapping("/user/{userId}/average")
    public ResponseEntity<ApiResponse<Double>> getAverageRating(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(ratingService.getAverageRating(userId)));
    }
}
