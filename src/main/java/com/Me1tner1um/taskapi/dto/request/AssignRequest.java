package com.Me1tner1um.taskapi.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AssignRequest {
    @NotNull
    private UUID assigneeId;
}
