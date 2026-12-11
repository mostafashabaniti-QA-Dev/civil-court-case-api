package com.mostafashaban.civilcourt.web;

import com.mostafashaban.civilcourt.service.AdminUserService;
import com.mostafashaban.civilcourt.web.dto.AuditEntryResponse;
import com.mostafashaban.civilcourt.web.dto.CreateUserRequest;
import com.mostafashaban.civilcourt.web.dto.UpdateUserRequest;
import com.mostafashaban.civilcourt.web.dto.UserResponse;
import com.mostafashaban.civilcourt.web.error.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Admin", description = "ADMIN only: user accounts and the global audit trail.")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping("/users")
    @Operation(summary = "List user accounts",
            description = "ADMIN only. Any other role gets 403, which is the quickest way to see the role checks "
                    + "are still enforced.")
    @ApiResponse(responseCode = "403", description = "The caller is not an admin",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public List<UserResponse> listUsers() {
        return adminUserService.listUsers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a user account",
            description = "ADMIN only. The username must be free; the password is stored as a BCrypt hash.")
    @ApiResponse(responseCode = "409", description = "That username is already taken",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "The caller is not an admin",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return adminUserService.createUser(request);
    }

    @PatchMapping("/users/{userId}")
    @Operation(summary = "Update a user account",
            description = "ADMIN only. role and enabled are both optional; only the fields you send change. "
                    + "An admin cannot disable their own account.")
    @ApiResponse(responseCode = "409", description = "The change is refused, such as an admin disabling themselves",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "No user with that id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public UserResponse updateUser(
            @Parameter(description = "Id of the user", example = "4") @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        return adminUserService.updateUser(userId, request);
    }

    @GetMapping("/audit")
    @Operation(summary = "Read the global audit trail",
            description = "ADMIN only. The newest actions across every case and account, newest first.")
    @ApiResponse(responseCode = "403", description = "The caller is not an admin",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public List<AuditEntryResponse> recentAudit() {
        return adminUserService.recentAudit();
    }
}
