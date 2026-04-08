package com.Me1tner1um.taskapi.controller;

import com.Me1tner1um.taskapi.dto.response.UserResponse;
import com.Me1tner1um.taskapi.model.Role;
import com.Me1tner1um.taskapi.model.User;
import com.Me1tner1um.taskapi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getMe(@AuthenticationPrincipal User currentUser) {
        return userService.getMe(currentUser.getUsername());
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/{id}/role")
    public UserResponse changeRole(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body
            ) {
        Role role = Role.valueOf(body.get("role"));
        return userService.changeRole(id, role);
    }
}
