package com.buddybuild.service;

import com.buddybuild.dto.request.CreateTeamRequest;
import com.buddybuild.dto.request.TeamLinkRequest;
import com.buddybuild.dto.request.TeamTaskRequest;
import com.buddybuild.dto.request.UpdateTeamRequest;
import com.buddybuild.dto.response.TeamResponse;
import com.buddybuild.entity.Team;
import com.buddybuild.entity.TeamLink;
import com.buddybuild.entity.TeamTask;
import com.buddybuild.entity.User;
import com.buddybuild.enums.ProjectStatus;
import com.buddybuild.enums.Role;
import com.buddybuild.enums.TaskStatus;
import com.buddybuild.exception.CustomException;
import com.buddybuild.exception.ResourceNotFoundException;
import com.buddybuild.mapper.TeamMapper;
import com.buddybuild.repository.TeamLinkRepository;
import com.buddybuild.repository.TeamRepository;
import com.buddybuild.repository.TeamTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamLinkRepository teamLinkRepository;
    private final TeamTaskRepository teamTaskRepository;
    private final UserService userService;
    private final TeamMapper teamMapper;

    // ── Create a new team ─────────────────────────────────────────────────────
    @Transactional
    public TeamResponse createTeam(String leaderEmail, CreateTeamRequest request) {
        User leader = userService.findByEmail(leaderEmail);

        // A user can only lead/be-in one team at a time
        if (leader.getTeam() != null) {
            throw new CustomException("You are already in a team. Leave your current team first.");
        }

        Team team = Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .techStack(request.getTechStack())
                .maxMembers(request.getMaxMembers())
                .leader(leader)
                .status(ProjectStatus.ACTIVE)
                .isOpen(true)
                .build();

        team = teamRepository.save(team);

        // Assign leader to the team and upgrade their role
        leader.setTeam(team);
        leader.setRole(Role.LEADER);
        team.getMembers().add(leader);
        userService.findByEmail(leaderEmail); // triggers save via cascade

        // Re-save leader with team assignment
        team = teamRepository.save(team);

        return teamMapper.toResponse(team);
    }

    // ── Get team by ID ────────────────────────────────────────────────────────
    public TeamResponse getTeamById(Long id) {
        Team team = findTeamById(id);
        return teamMapper.toResponse(team);
    }

    // ── List all open teams ───────────────────────────────────────────────────
    public List<TeamResponse> getOpenTeams() {
        return teamRepository.findByIsOpenTrue().stream()
                .map(teamMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ── Search teams by keyword ───────────────────────────────────────────────
    public List<TeamResponse> searchTeams(String keyword) {
        return teamRepository.searchOpenTeams(keyword).stream()
                .map(teamMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TeamResponse updateTeam(String leaderEmail, Long teamId, UpdateTeamRequest request) {
        Team team = findTeamById(teamId);
        assertIsLeader(leaderEmail, team);

        if (request.getMaxMembers() < team.getMembers().size()) {
            throw new CustomException("Max members cannot be lower than current team size.");
        }

        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team.setTechStack(request.getTechStack());
        team.setMaxMembers(request.getMaxMembers());
        team.setOpen(request.getOpen());

        return teamMapper.toResponse(teamRepository.save(team));
    }

    // ── Close / open team for new members ────────────────────────────────────
    @Transactional
    public TeamResponse toggleTeamOpen(String leaderEmail, Long teamId) {
        Team team = findTeamById(teamId);
        assertIsLeader(leaderEmail, team);

        team.setOpen(!team.isOpen());
        return teamMapper.toResponse(teamRepository.save(team));
    }

    // ── Mark team project as COMPLETED ───────────────────────────────────────
    @Transactional
    public TeamResponse markCompleted(String leaderEmail, Long teamId) {
        Team team = findTeamById(teamId);
        assertIsLeader(leaderEmail, team);

        team.setStatus(ProjectStatus.COMPLETED);
        team.setOpen(false);
        return teamMapper.toResponse(teamRepository.save(team));
    }

    // ── Remove a member from the team (leader only) ───────────────────────────
    @Transactional
    public TeamResponse removeMember(String leaderEmail, Long teamId, Long memberId) {
        Team team = findTeamById(teamId);
        assertIsLeader(leaderEmail, team);

        User member = userService.getUserEntity(memberId);

        if (member.getId().equals(team.getLeader().getId())) {
            throw new CustomException("Leader cannot remove themselves. Use disband instead.");
        }

        member.setTeam(null);
        member.setRole(Role.STUDENT);
        team.getMembers().remove(member);

        return teamMapper.toResponse(teamRepository.save(team));
    }

    // ── Leave a team ──────────────────────────────────────────────────────────
    @Transactional
    public void leaveTeam(String email) {
        User user = userService.findByEmail(email);

        if (user.getTeam() == null) {
            throw new CustomException("You are not in any team.");
        }
        if (user.getRole() == Role.LEADER) {
            throw new CustomException("Leaders cannot leave. Disband the team instead.");
        }

        Team team = user.getTeam();
        team.getMembers().remove(user);
        user.setTeam(null);
        user.setRole(Role.STUDENT);
        teamRepository.save(team);
    }

    public List<TeamResponse.LinkSummary> getTeamLinks(String email, Long teamId) {
        Team team = findTeamById(teamId);
        assertIsMember(email, team);

        return teamLinkRepository.findByTeamIdOrderByCreatedAtAsc(teamId).stream()
                .map(link -> TeamResponse.LinkSummary.builder()
                        .id(link.getId())
                        .label(link.getLabel())
                        .url(link.getUrl())
                        .type(link.getType())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public TeamResponse.LinkSummary addTeamLink(String leaderEmail, Long teamId, TeamLinkRequest request) {
        Team team = findTeamById(teamId);
        assertIsLeader(leaderEmail, team);

        TeamLink link = TeamLink.builder()
                .team(team)
                .label(request.getLabel())
                .url(request.getUrl())
                .type(request.getType())
                .build();

        link = teamLinkRepository.save(link);
        return TeamResponse.LinkSummary.builder()
                .id(link.getId())
                .label(link.getLabel())
                .url(link.getUrl())
                .type(link.getType())
                .build();
    }

    @Transactional
    public TeamResponse.LinkSummary updateTeamLink(String leaderEmail, Long teamId, Long linkId, TeamLinkRequest request) {
        Team team = findTeamById(teamId);
        assertIsLeader(leaderEmail, team);

        TeamLink link = teamLinkRepository.findById(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("Link not found with id: " + linkId));
        if (!link.getTeam().getId().equals(teamId)) {
            throw new CustomException("Link does not belong to this team.");
        }

        link.setLabel(request.getLabel());
        link.setUrl(request.getUrl());
        link.setType(request.getType());
        link = teamLinkRepository.save(link);

        return TeamResponse.LinkSummary.builder()
                .id(link.getId())
                .label(link.getLabel())
                .url(link.getUrl())
                .type(link.getType())
                .build();
    }

    @Transactional
    public void deleteTeamLink(String leaderEmail, Long teamId, Long linkId) {
        Team team = findTeamById(teamId);
        assertIsLeader(leaderEmail, team);

        TeamLink link = teamLinkRepository.findById(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("Link not found with id: " + linkId));
        if (!link.getTeam().getId().equals(teamId)) {
            throw new CustomException("Link does not belong to this team.");
        }
        teamLinkRepository.delete(link);
    }

    public List<TeamResponse.TaskSummary> getTeamTasks(String email, Long teamId) {
        Team team = findTeamById(teamId);
        assertIsMember(email, team);

        return teamTaskRepository.findByTeamIdOrderByCreatedAtAsc(teamId).stream()
                .map(task -> TeamResponse.TaskSummary.builder()
                        .id(task.getId())
                        .title(task.getTitle())
                        .description(task.getDescription())
                        .status(task.getStatus().name())
                        .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                        .assigneeName(task.getAssignee() != null ? task.getAssignee().getFullName() : null)
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public TeamResponse.TaskSummary addTeamTask(String email, Long teamId, TeamTaskRequest request) {
        Team team = findTeamById(teamId);
        assertIsMember(email, team);

        User assignee = request.getAssigneeId() != null ? userService.getUserEntity(request.getAssigneeId()) : null;
        if (assignee != null && (assignee.getTeam() == null || !assignee.getTeam().getId().equals(teamId))) {
            throw new CustomException("Task assignee must be a member of the team.");
        }

        TeamTask task = TeamTask.builder()
                .team(team)
                .assignee(assignee)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .build();

        task = teamTaskRepository.save(task);
        return toTaskSummary(task);
    }

    @Transactional
    public TeamResponse.TaskSummary updateTeamTask(String email, Long teamId, Long taskId, TeamTaskRequest request) {
        Team team = findTeamById(teamId);
        assertIsMember(email, team);

        TeamTask task = teamTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        if (!task.getTeam().getId().equals(teamId)) {
            throw new CustomException("Task does not belong to this team.");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            task.setTitle(request.getTitle());
        }
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getAssigneeId() != null) {
            User assignee = userService.getUserEntity(request.getAssigneeId());
            if (assignee.getTeam() == null || !assignee.getTeam().getId().equals(teamId)) {
                throw new CustomException("Task assignee must be a member of the team.");
            }
            task.setAssignee(assignee);
        }

        return toTaskSummary(teamTaskRepository.save(task));
    }

    @Transactional
    public void deleteTeamTask(String email, Long teamId, Long taskId) {
        Team team = findTeamById(teamId);
        assertIsMember(email, team);

        TeamTask task = teamTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        if (!task.getTeam().getId().equals(teamId)) {
            throw new CustomException("Task does not belong to this team.");
        }
        teamTaskRepository.delete(task);
    }

    // ── Internal helpers ──────────────────────────────────────────────────────
    public Team findTeamById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + id));
    }

    private void assertIsLeader(String email, Team team) {
        if (!team.getLeader().getEmail().equals(email)) {
            throw new CustomException("Only the team leader can perform this action.");
        }
    }

    private void assertIsMember(String email, Team team) {
        boolean isMember = team.getMembers().stream().anyMatch(member -> member.getEmail().equals(email));
        if (!isMember) {
            throw new CustomException("Only team members can perform this action.");
        }
    }

    private TeamResponse.TaskSummary toTaskSummary(TeamTask task) {
        return TeamResponse.TaskSummary.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus().name())
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .assigneeName(task.getAssignee() != null ? task.getAssignee().getFullName() : null)
                .build();
    }
}
