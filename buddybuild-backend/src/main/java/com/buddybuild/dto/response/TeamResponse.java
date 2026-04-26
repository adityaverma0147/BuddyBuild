package com.buddybuild.dto.response;

import com.buddybuild.enums.ProjectStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TeamResponse {
    private Long id;
    private String name;
    private String description;
    private String techStack;
    private int maxMembers;
    private int currentMembers;
    private boolean isOpen;
    private ProjectStatus status;
    private Long leaderId;
    private String leaderName;
    private List<MemberSummary> members;
    private List<LinkSummary> links;
    private List<TaskSummary> tasks;
    private LocalDateTime createdAt;

    @Data
    @Builder
    public static class MemberSummary {
        private Long id;
        private String fullName;
        private String role;
    }

    @Data
    @Builder
    public static class LinkSummary {
        private Long id;
        private String label;
        private String url;
        private String type;
    }

    @Data
    @Builder
    public static class TaskSummary {
        private Long id;
        private String title;
        private String description;
        private String status;
        private Long assigneeId;
        private String assigneeName;
    }
}
