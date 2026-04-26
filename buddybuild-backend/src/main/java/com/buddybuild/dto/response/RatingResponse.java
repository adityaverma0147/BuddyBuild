package com.buddybuild.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RatingResponse {
    private Long id;
    private Long raterId;
    private String raterName;
    private Long rateeId;
    private String rateeName;
    private Long teamId;
    private String teamName;
    private int score;
    private String comment;
    private LocalDateTime createdAt;
}
