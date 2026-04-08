package com.Me1tner1um.taskapi.service;

import com.Me1tner1um.taskapi.dto.request.StatusUpdateRequest;
import com.Me1tner1um.taskapi.dto.request.TaskRequest;
import com.Me1tner1um.taskapi.dto.response.TaskResponse;
import com.Me1tner1um.taskapi.exception.ResourceNotFoundException;
import com.Me1tner1um.taskapi.model.*;
import com.Me1tner1um.taskapi.repository.TaskRepository;
import com.Me1tner1um.taskapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserService userService;

    @InjectMocks
    private TaskService taskService;

    @Test
    void create_validRequest_returnsResponse() {
        User creator = User.builder()
                .id(UUID.randomUUID())
                .username("creator")
                .email("creator@test.com")
                .role(Role.ROLE_USER)
                .build();

        TaskRequest request = new TaskRequest();
        request.setTitle("Fix bug");
        request.setPriority(TaskPriority.HIGH);

        Task savedTask = new Task();
        savedTask.setId(UUID.randomUUID());
        savedTask.setTitle("Fix bug");
        savedTask.setPriority(TaskPriority.HIGH);
        savedTask.setStatus(TaskStatus.TODO);
        savedTask.setCreatedBy(creator);

        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);
        when(userService.toResponse(creator)).thenCallRealMethod();

        TaskResponse response = taskService.create(request, creator);

        assertThat(response.getTitle()).isEqualTo("Fix bug");
        assertThat(response.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void updateStatus_invalidTransition_throwsException() {
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setStatus(TaskStatus.DONE); // финальный статус

        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));

        StatusUpdateRequest request = new StatusUpdateRequest();
        request.setStatus(TaskStatus.TODO); // нельзя вернуться из DONE в TODO

        assertThatThrownBy(() -> taskService.updateStatus(task.getId(), request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid status transition");
    }

    @Test
    void create_nonExistingAssignee_throwsException() {
        User creator = User.builder().id(UUID.randomUUID()).username("creator")
                .email("c@c.com").role(Role.ROLE_USER).build();

        UUID fakeAssigneeId = UUID.randomUUID();
        TaskRequest request = new TaskRequest();
        request.setTitle("Task");
        request.setPriority(TaskPriority.LOW);
        request.setAssigneeId(fakeAssigneeId);

        when(userRepository.findById(fakeAssigneeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.create(request, creator))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}