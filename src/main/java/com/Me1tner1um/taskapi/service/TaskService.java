package com.Me1tner1um.taskapi.service;

import com.Me1tner1um.taskapi.dto.request.AssignRequest;
import com.Me1tner1um.taskapi.dto.request.StatusUpdateRequest;
import com.Me1tner1um.taskapi.dto.request.TaskRequest;
import com.Me1tner1um.taskapi.dto.response.TaskResponse;
import com.Me1tner1um.taskapi.exception.ResourceNotFoundException;
import com.Me1tner1um.taskapi.model.Task;
import com.Me1tner1um.taskapi.model.TaskPriority;
import com.Me1tner1um.taskapi.model.TaskStatus;
import com.Me1tner1um.taskapi.model.User;
import com.Me1tner1um.taskapi.repository.TaskRepository;
import com.Me1tner1um.taskapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public TaskResponse create(TaskRequest request, User currentUser) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDeadline(request.getDeadline());
        task.setCreatedBy(currentUser);

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            task.setAssignee(assignee);
        }
        return toResponse(taskRepository.save(task));
    }

    public Page<TaskResponse> getAll(TaskStatus status, TaskPriority priority,
                                     UUID assigneeId, Pageable pageable) {
        // было: Specification.where(null)
        // стало: явно типизированная пустая Specification
        Specification<Task> spec = (root, query, cb) -> cb.conjunction();

        if (status != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), status));
        }
        if (priority != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (assigneeId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("assignee").get("id"), assigneeId));
        }

        return taskRepository.findAll(spec, pageable).map(this::toResponse);
    }

    public TaskResponse getById(UUID id) {
        return toResponse(findTask(id));
    }

    public TaskResponse update(UUID id, TaskRequest request) {
        Task task = findTask(id);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDeadline(request.getDeadline());

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        return toResponse(taskRepository.save(task));
    }

    public TaskResponse updateStatus(UUID id, StatusUpdateRequest request) {
        Task task = findTask(id);
        validateTransition(task.getStatus(), request.getStatus());
        task.setStatus(request.getStatus());
        return toResponse(taskRepository.save(task));
    }

    public TaskResponse assign(UUID id, AssignRequest request) {
        Task task = findTask(id);
        User assignee = userRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        task.setAssignee(assignee);
        return toResponse(taskRepository.save(task));
    }

    public void delete(UUID id) {
        taskRepository.delete(findTask(id));
    }

    private void validateTransition(TaskStatus from, TaskStatus to) {
        Set<TaskStatus> allowed = switch (from) {
            case TODO -> Set.of(TaskStatus.IN_PROGRESS, TaskStatus.CANCELLED);
            case IN_PROGRESS -> Set.of(TaskStatus.DONE, TaskStatus.CANCELLED);
            case DONE, CANCELLED -> Set.of();
        };

        if (!allowed.contains(to)) {
            throw new IllegalStateException(
                    "Invalid status transition: " + from + " -> " + to
            );
        }
    }

    private Task findTask(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
    }

    public TaskResponse toResponse(Task task) {
        TaskResponse r = new TaskResponse();
        r.setId(task.getId());
        r.setTitle(task.getTitle());
        r.setDescription(task.getDescription());
        r.setStatus(task.getStatus());
        r.setPriority(task.getPriority());
        r.setDeadline(task.getDeadline());
        r.setCreatedAt(task.getCreatedAt());
        r.setUpdatedAt(task.getUpdatedAt());
        r.setCreatedBy(userService.toResponse(task.getCreatedBy()));
        if (task.getAssignee() != null) {
            r.setAssignee(userService.toResponse(task.getAssignee()));
        }
        return r;
    }
}
