package com.buddybuild.dto.request;

import com.buddybuild.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamTaskRequest {

    @NotBlank(message = "Task title is required")
    private String title;

    private String description;
    private Long assigneeId;
    private TaskStatus status;
}
