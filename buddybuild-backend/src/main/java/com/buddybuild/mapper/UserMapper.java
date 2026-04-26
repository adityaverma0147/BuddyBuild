package com.buddybuild.mapper;

import com.buddybuild.dto.response.UserResponse;
import com.buddybuild.entity.User;
import com.buddybuild.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final RatingRepository ratingRepository;

    public UserResponse toResponse(User user) {
        // Build the flat list of SkillResponse from the user's StudentSkill join records
        List<UserResponse.SkillResponse> skills = user.getSkills().stream()
                .map(ss -> UserResponse.SkillResponse.builder()
                        .skillId(ss.getSkill().getId())
                        .skillName(ss.getSkill().getName())
                        .proficiency(ss.getProficiency())
                        .build())
                .collect(Collectors.toList());

        Double avgRating = ratingRepository.findAverageScoreByUserId(user.getId());

        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .bio(user.getBio())
                .profilePicture(user.getProfilePicture())
                .githubUrl(user.getGithubUrl())
                .linkedinUrl(user.getLinkedinUrl())
                .portfolioUrl(user.getPortfolioUrl())
                .semester(user.getSemester())
                .section(user.getSection())
                .role(user.getRole())
                .teamId(user.getTeam() != null ? user.getTeam().getId() : null)
                .teamName(user.getTeam() != null ? user.getTeam().getName() : null)
                .skills(skills)
                .averageRating(avgRating)
                .enabled(user.isEnabled())
                .accountLocked(user.isAccountLocked())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .accountLockedUntil(user.getAccountLockedUntil())
                .deleted(user.isDeleted())
                .deletedAt(user.getDeletedAt())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
