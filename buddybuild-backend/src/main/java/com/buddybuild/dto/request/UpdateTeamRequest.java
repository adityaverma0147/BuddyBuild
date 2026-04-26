package com.buddybuild.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateTeamRequest {

    @NotBlank(message = "Team name is required")
    private String name;

    private String description;
    private String techStack;

    @NotNull(message = "Max members is required")
    @Min(value = 2, message = "Team must allow at least 2 members")
    private Integer maxMembers;

    @NotNull(message = "Open state is required")
    private Boolean open;
}
