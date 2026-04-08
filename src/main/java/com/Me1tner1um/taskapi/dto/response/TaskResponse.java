package com.Me1tner1um.taskapi.dto.response;

import com.Me1tner1um.taskapi.model.TaskPriority;
import com.Me1tner1um.taskapi.model.TaskStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TaskResponse {
    private UUID id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate deadline;
    private UserResponse createdBy;
    private UserResponse assignee;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

