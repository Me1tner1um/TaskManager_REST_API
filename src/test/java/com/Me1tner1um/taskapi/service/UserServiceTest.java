package com.Me1tner1um.taskapi.service;

import com.Me1tner1um.taskapi.dto.response.UserResponse;
import com.Me1tner1um.taskapi.exception.ResourceNotFoundException;
import com.Me1tner1um.taskapi.model.Role;
import com.Me1tner1um.taskapi.model.User;
import com.Me1tner1um.taskapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getMe_existingUser_returnsResponse() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@test.com")
                .role(Role.ROLE_USER)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserResponse response = userService.getMe("testuser");

        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getEmail()).isEqualTo("test@test.com");
    }

    @Test
    void getMe_nonExistingUser_throwsException() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getMe("ghost"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
