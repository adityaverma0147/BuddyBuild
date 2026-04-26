package com.buddybuild.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProjectHistoryResponse {
    private Long id;
    private String projectName;
    private String role;
    private String semester;
    private Integer teamSize;
    private String description;
    private String techStack;
    private String githubLink;
}
