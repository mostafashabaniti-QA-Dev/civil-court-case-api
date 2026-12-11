package com.mostafashaban.civilcourt.web;

import com.mostafashaban.civilcourt.service.AdminUserService;
import com.mostafashaban.civilcourt.web.dto.AuditEntryResponse;
import com.mostafashaban.civilcourt.web.dto.CreateUserRequest;
import com.mostafashaban.civilcourt.web.dto.UpdateUserRequest;
import com.mostafashaban.civilcourt.web.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Admin-only endpoints: user management and the global audit trail. */
@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping("/users")
    public List<UserResponse> listUsers() {
        return adminUserService.listUsers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return adminUserService.createUser(request);
    }

    @PatchMapping("/users/{userId}")
    public UserResponse updateUser(@PathVariable Long userId,
                                   @Valid @RequestBody UpdateUserRequest request) {
        return adminUserService.updateUser(userId, request);
    }

    @GetMapping("/audit")
    public List<AuditEntryResponse> recentAudit() {
        return adminUserService.recentAudit();
    }
}
