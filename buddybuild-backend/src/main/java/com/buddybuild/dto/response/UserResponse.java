package com.buddybuild.dto.response;

import com.buddybuild.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private String bio;
    private String profilePicture;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;
    private String semester;
    private String section;
    private Role role;
    private Long teamId;
    private String teamName;
    private List<SkillResponse> skills;
    private Double averageRating;
    private boolean enabled;
    private boolean accountLocked;
    private Integer failedLoginAttempts;
    private LocalDateTime accountLockedUntil;
    private boolean deleted;
    private LocalDateTime deletedAt;
    private LocalDateTime createdAt;

    @Data
    @Builder
    public static class SkillResponse {
        private Long skillId;
        private String skillName;
        private String proficiency;
    }
}
