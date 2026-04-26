package com.buddybuild.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddSkillRequest {

    @NotBlank(message = "Skill name is required")
    private String skillName;

    @NotBlank(message = "Proficiency level is required")
    private String proficiency;  // BEGINNER, INTERMEDIATE, ADVANCED
}
