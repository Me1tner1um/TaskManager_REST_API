package com.Me1tner1um.taskapi.dto.request;

import com.Me1tner1um.taskapi.model.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    @NotNull
    private TaskStatus status;
}
