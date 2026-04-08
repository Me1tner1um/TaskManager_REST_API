package com.Me1tner1um.taskapi.dto.request;

import com.Me1tner1um.taskapi.model.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class TaskRequest {
    @NotBlank
    private String title;
    private String description;

    @NotNull
    private TaskPriority priority;

    private LocalDate deadline;
    private UUID assigneeId;
}
