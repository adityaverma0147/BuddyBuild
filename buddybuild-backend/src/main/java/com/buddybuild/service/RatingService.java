package com.buddybuild.service;

import com.buddybuild.dto.request.RatingRequest;
import com.buddybuild.dto.response.RatingResponse;
import com.buddybuild.entity.*;
import com.buddybuild.exception.CustomException;
import com.buddybuild.mapper.RatingMapper;
import com.buddybuild.repository.RatingRepository;
import com.buddybuild.util.ValidationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserService userService;
    private final TeamService teamService;
    private final RatingMapper ratingMapper;

    // ── Submit a rating ───────────────────────────────────────────────────────
    @Transactional
    public RatingResponse submitRating(String raterEmail, RatingRequest request) {
        ValidationUtil.validateRatingScore(request.getScore());

        User rater = userService.findByEmail(raterEmail);
        User ratee = userService.getUserEntity(request.getRateeId());
        Team team  = teamService.findTeamById(request.getTeamId());

        if (rater.getId().equals(ratee.getId()))
            throw new CustomException("You cannot rate yourself.");

        // Both must belong to the same team
        boolean raterInTeam = team.getMembers().stream().anyMatch(m -> m.getId().equals(rater.getId()));
        boolean rateeInTeam = team.getMembers().stream().anyMatch(m -> m.getId().equals(ratee.getId()));

        if (!raterInTeam || !rateeInTeam)
            throw new CustomException("Both users must be members of the specified team to exchange ratings.");

        // One rating per rater–ratee pair per team
        if (ratingRepository.existsByRaterIdAndRateeIdAndTeamId(rater.getId(), ratee.getId(), team.getId()))
            throw new CustomException("You have already rated this teammate in this team.");

        Rating rating = ratingRepository.save(Rating.builder()
                .rater(rater)
                .ratee(ratee)
                .team(team)
                .score(request.getScore())
                .comment(request.getComment())
                .build());

        return ratingMapper.toResponse(rating);
    }

    // ── Get all ratings received by a user ────────────────────────────────────
    public List<RatingResponse> getRatingsForUser(Long userId) {
        return ratingRepository.findByRateeId(userId).stream()
                .map(ratingMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get average rating for a user ─────────────────────────────────────────
    public Double getAverageRating(Long userId) {
        Double avg = ratingRepository.findAverageScoreByUserId(userId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }
}
