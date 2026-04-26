package com.buddybuild.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JoinRequestDTO {

    @NotNull(message = "Team ID is required")
    private Long teamId;

    private String message;  // Optional message to the team leader
}
