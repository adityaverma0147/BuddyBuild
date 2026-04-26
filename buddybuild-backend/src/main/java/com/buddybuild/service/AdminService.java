package com.buddybuild.service;

import com.buddybuild.dto.response.RatingResponse;
import com.buddybuild.dto.response.RequestResponse;
import com.buddybuild.dto.response.TeamResponse;
import com.buddybuild.dto.response.UserResponse;
import com.buddybuild.entity.*;
import com.buddybuild.enums.Role;
import com.buddybuild.exception.CustomException;
import com.buddybuild.exception.ResourceNotFoundException;
import com.buddybuild.mapper.RatingMapper;
import com.buddybuild.mapper.TeamMapper;
import com.buddybuild.mapper.UserMapper;
import com.buddybuild.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final RequestRepository requestRepository;
    private final RatingRepository ratingRepository;
    private final SkillRepository skillRepository;
    private final ProjectHistoryRepository projectHistoryRepository;
    private final TeamLinkRepository teamLinkRepository;
    private final TeamTaskRepository teamTaskRepository;
    private final UserMapper userMapper;
    private final TeamMapper teamMapper;
    private final RatingMapper ratingMapper;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getUser(Long id) {
        return userMapper.toResponse(findUser(id));
    }

    @Transactional
    public UserResponse unlockUser(Long id) {
        User user = findUser(id);
        user.setAccountLocked(false);
        user.setAccountLockedUntil(null);
        user.setFailedLoginAttempts(0);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void softDeleteUser(Long id, String adminEmail) {
        User user = findUser(id);
        if (user.getEmail().equals(adminEmail)) {
            throw new CustomException("Admins cannot delete their own account.");
        }
        if (user.isDeleted()) {
            return;
        }

        projectHistoryRepository.deleteAll(projectHistoryRepository.findByUserId(user.getId()));
        user.getSkills().clear();

        user.setFullName("User no longer exists");
        user.setEmail("deleted_user_" + user.getId() + "@buddybuild.local");
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setBio(null);
        user.setProfilePicture(null);
        user.setGithubUrl(null);
        user.setLinkedinUrl(null);
        user.setPortfolioUrl(null);
        user.setSemester(null);
        user.setSection(null);
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        user.setAccountLockedUntil(null);
        user.setEnabled(false);
        user.setDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setRole(Role.STUDENT);

        userRepository.save(user);
    }

    public List<TeamResponse> getTeams() {
        return teamRepository.findAll().stream()
                .map(teamMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TeamResponse toggleTeamOpen(Long id) {
        Team team = findTeam(id);
        team.setOpen(!team.isOpen());
        return teamMapper.toResponse(teamRepository.save(team));
    }

    @Transactional
    public TeamResponse completeTeam(Long id) {
        Team team = findTeam(id);
        team.setStatus(com.buddybuild.enums.ProjectStatus.COMPLETED);
        team.setOpen(false);
        return teamMapper.toResponse(teamRepository.save(team));
    }

    @Transactional
    public void deleteTeam(Long id) {
        Team team = findTeam(id);
        List<User> members = new ArrayList<>(team.getMembers());
        members.forEach(member -> {
            member.setTeam(null);
            if (member.getRole() != Role.ADMIN) {
                member.setRole(Role.STUDENT);
            }
        });
        userRepository.saveAll(members);

        ratingRepository.deleteAll(ratingRepository.findByTeamId(id));
        requestRepository.deleteAll(requestRepository.findByTeamId(id));
        teamTaskRepository.deleteAll(teamTaskRepository.findByTeamIdOrderByCreatedAtAsc(id));
        teamLinkRepository.deleteAll(teamLinkRepository.findByTeamIdOrderByCreatedAtAsc(id));
        teamRepository.delete(team);
    }

    public List<RequestResponse> getRequests() {
        return requestRepository.findAll().stream()
                .map(this::toRequestResponse)
                .collect(Collectors.toList());
    }

    public void deleteRequest(Long id) {
        if (!requestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Request not found with id: " + id);
        }
        requestRepository.deleteById(id);
    }

    public List<RatingResponse> getRatings() {
        return ratingRepository.findAll().stream()
                .map(ratingMapper::toResponse)
                .collect(Collectors.toList());
    }

    public void deleteRating(Long id) {
        if (!ratingRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rating not found with id: " + id);
        }
        ratingRepository.deleteById(id);
    }

    public List<Map<String, Object>> getSkills() {
        return skillRepository.findAll().stream()
                .map(skill -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", skill.getId());
                    row.put("name", skill.getName());
                    row.put("category", skill.getCategory());
                    return row;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteSkill(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + id));
        List<User> users = userRepository.findAll();
        users.forEach(user -> user.getSkills().removeIf(studentSkill ->
                studentSkill.getSkill().getId().equals(id)));
        userRepository.saveAll(users);
        skillRepository.delete(skill);
    }

    public List<Map<String, Object>> getProjects() {
        return projectHistoryRepository.findAll().stream()
                .map(project -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", project.getId());
                    row.put("projectName", project.getProjectName());
                    row.put("role", project.getRole());
                    row.put("semester", project.getSemester());
                    row.put("teamSize", project.getTeamSize());
                    row.put("description", project.getDescription());
                    row.put("techStack", project.getTechStack());
                    row.put("githubLink", project.getGithubLink());
                    row.put("userId", project.getUser().getId());
                    row.put("userName", project.getUser().getFullName());
                    return row;
                })
                .collect(Collectors.toList());
    }

    public void deleteProject(Long id) {
        if (!projectHistoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project history not found with id: " + id);
        }
        projectHistoryRepository.deleteById(id);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private Team findTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + id));
    }

    private RequestResponse toRequestResponse(Request request) {
        return RequestResponse.builder()
                .id(request.getId())
                .senderId(request.getSender().getId())
                .senderName(request.getSender().getFullName())
                .senderEmail(request.getSender().getEmail())
                .teamId(request.getTeam().getId())
                .teamName(request.getTeam().getName())
                .message(request.getMessage())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .build();
    }
}
