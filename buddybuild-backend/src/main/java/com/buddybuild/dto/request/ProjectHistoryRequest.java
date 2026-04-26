package com.buddybuild.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectHistoryRequest {

    @NotBlank(message = "Project title is required")
    private String projectName;

    @NotBlank(message = "Role is required")
    private String role;

    private String semester;
    private Integer teamSize;
    private String description;
    private String techStack;
    private String githubLink;
}
