package com.buddybuild.mapper;

import com.buddybuild.dto.response.TeamResponse;
import com.buddybuild.entity.Team;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TeamMapper {

    public TeamResponse toResponse(Team team) {
        List<TeamResponse.MemberSummary> members = team.getMembers().stream()
                .map(u -> TeamResponse.MemberSummary.builder()
                        .id(u.getId())
                        .fullName(u.getFullName())
                        .role(u.getRole().name())
                        .build())
                .collect(Collectors.toList());

        List<TeamResponse.LinkSummary> links = team.getLinks().stream()
                .map(link -> TeamResponse.LinkSummary.builder()
                        .id(link.getId())
                        .label(link.getLabel())
                        .url(link.getUrl())
                        .type(link.getType())
                        .build())
                .collect(Collectors.toList());

        List<TeamResponse.TaskSummary> tasks = team.getTasks().stream()
                .map(task -> TeamResponse.TaskSummary.builder()
                        .id(task.getId())
                        .title(task.getTitle())
                        .description(task.getDescription())
                        .status(task.getStatus().name())
                        .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                        .assigneeName(task.getAssignee() != null ? task.getAssignee().getFullName() : null)
                        .build())
                .collect(Collectors.toList());

        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .techStack(team.getTechStack())
                .maxMembers(team.getMaxMembers())
                .currentMembers(team.getMembers().size())
                .isOpen(team.isOpen())
                .status(team.getStatus())
                .leaderId(team.getLeader().getId())
                .leaderName(team.getLeader().getFullName())
                .members(members)
                .links(links)
                .tasks(tasks)
                .createdAt(team.getCreatedAt())
                .build();
    }
}
