package com.buddybuild.service;

import com.buddybuild.dto.request.AddSkillRequest;
import com.buddybuild.dto.request.ProjectHistoryRequest;
import com.buddybuild.dto.request.UpdateProfileRequest;
import com.buddybuild.dto.response.ProjectHistoryResponse;
import com.buddybuild.dto.response.UserResponse;
import com.buddybuild.entity.*;
import com.buddybuild.exception.CustomException;
import com.buddybuild.exception.ResourceNotFoundException;
import com.buddybuild.mapper.UserMapper;
import com.buddybuild.repository.*;
import com.buddybuild.util.ValidationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final ProjectHistoryRepository projectHistoryRepository;
    private final UserMapper userMapper;

    // ── Get current user's profile ───────────────────────────────────────────
    public UserResponse getProfile(String email) {
        User user = findByEmail(email);
        return userMapper.toResponse(user);
    }

    // ── Get any user's profile by ID ─────────────────────────────────────────
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(getUserEntity(id));
    }

    public User getUserEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    // ── Update bio, name, profile picture ────────────────────────────────────
    @Transactional
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findByEmail(email);

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getProfilePicture() != null) {
            user.setProfilePicture(request.getProfilePicture());
        }
        if (request.getSemester() != null) {
            user.setSemester(request.getSemester());
        }
        if (request.getSection() != null) {
            user.setSection(request.getSection());
        }
        if (request.getGithubUrl() != null) {
            user.setGithubUrl(request.getGithubUrl());
        }
        if (request.getLinkedinUrl() != null) {
            user.setLinkedinUrl(request.getLinkedinUrl());
        }
        if (request.getPortfolioUrl() != null) {
            user.setPortfolioUrl(request.getPortfolioUrl());
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    // ── Add a skill to the current user ──────────────────────────────────────
    @Transactional
    public UserResponse addSkill(String email, AddSkillRequest request) {
        ValidationUtil.validateProficiency(request.getProficiency());

        User user = findByEmail(email);

        // Find or create the Skill master record
        Skill skill = skillRepository.findByNameIgnoreCase(request.getSkillName())
                .orElseGet(() -> skillRepository.save(
                        Skill.builder()
                                .name(request.getSkillName())
                                .build()
                ));

        // Check for duplicate skill on this user
        boolean alreadyHas = user.getSkills().stream()
                .anyMatch(ss -> ss.getSkill().getId().equals(skill.getId()));
        if (alreadyHas) {
            throw new CustomException("You already have the skill: " + skill.getName());
        }

        StudentSkill studentSkill = StudentSkill.builder()
                .user(user)
                .skill(skill)
                .proficiency(request.getProficiency().toUpperCase())
                .build();

        user.getSkills().add(studentSkill);
        return userMapper.toResponse(userRepository.save(user));
    }

    // ── Remove a skill ───────────────────────────────────────────────────────
    @Transactional
    public UserResponse removeSkill(String email, Long skillId) {
        User user = findByEmail(email);

        boolean removed = user.getSkills().removeIf(
                ss -> ss.getSkill().getId().equals(skillId)
        );

        if (!removed) {
            throw new ResourceNotFoundException("Skill not found on your profile");
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    // ── Get all users (admin view) ────────────────────────────────────────────
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ProjectHistoryResponse> getProjectHistory(String email) {
        User user = findByEmail(email);
        return projectHistoryRepository.findByUserId(user.getId()).stream()
                .map(this::toProjectHistoryResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProjectHistoryResponse addProjectHistory(String email, ProjectHistoryRequest request) {
        User user = findByEmail(email);

        ProjectHistory project = ProjectHistory.builder()
                .user(user)
                .projectName(request.getProjectName())
                .role(request.getRole())
                .semester(request.getSemester())
                .teamSize(request.getTeamSize())
                .description(request.getDescription())
                .techStack(request.getTechStack())
                .githubLink(request.getGithubLink())
                .build();

        return toProjectHistoryResponse(projectHistoryRepository.save(project));
    }

    @Transactional
    public ProjectHistoryResponse updateProjectHistory(String email, Long projectId, ProjectHistoryRequest request) {
        User user = findByEmail(email);
        ProjectHistory project = projectHistoryRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (!project.getUser().getId().equals(user.getId())) {
            throw new CustomException("You can only update your own project history.");
        }

        project.setProjectName(request.getProjectName());
        project.setRole(request.getRole());
        project.setSemester(request.getSemester());
        project.setTeamSize(request.getTeamSize());
        project.setDescription(request.getDescription());
        project.setTechStack(request.getTechStack());
        project.setGithubLink(request.getGithubLink());

        return toProjectHistoryResponse(projectHistoryRepository.save(project));
    }

    @Transactional
    public void deleteProjectHistory(String email, Long projectId) {
        User user = findByEmail(email);
        ProjectHistory project = projectHistoryRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (!project.getUser().getId().equals(user.getId())) {
            throw new CustomException("You can only delete your own project history.");
        }

        projectHistoryRepository.delete(project);
    }

    // ── Helper ───────────────────────────────────────────────────────────────
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private ProjectHistoryResponse toProjectHistoryResponse(ProjectHistory project) {
        return ProjectHistoryResponse.builder()
                .id(project.getId())
                .projectName(project.getProjectName())
                .role(project.getRole())
                .semester(project.getSemester())
                .teamSize(project.getTeamSize())
                .description(project.getDescription())
                .techStack(project.getTechStack())
                .githubLink(project.getGithubLink())
                .build();
    }
}
