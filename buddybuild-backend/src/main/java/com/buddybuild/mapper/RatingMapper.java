package com.buddybuild.mapper;

import com.buddybuild.dto.response.RatingResponse;
import com.buddybuild.entity.Rating;
import org.springframework.stereotype.Component;

@Component
public class RatingMapper {

    public RatingResponse toResponse(Rating rating) {
        return RatingResponse.builder()
                .id(rating.getId())
                .raterId(rating.getRater().getId())
                .raterName(rating.getRater().getFullName())
                .rateeId(rating.getRatee().getId())
                .rateeName(rating.getRatee().getFullName())
                .teamId(rating.getTeam().getId())
                .teamName(rating.getTeam().getName())
                .score(rating.getScore())
                .comment(rating.getComment())
                .createdAt(rating.getCreatedAt())
                .build();
    }
}
