package com.mostafashaban.civilcourt.web;

import com.mostafashaban.civilcourt.service.AuthService;
import com.mostafashaban.civilcourt.web.dto.LoginRequest;
import com.mostafashaban.civilcourt.web.dto.LoginResponse;
import com.mostafashaban.civilcourt.web.dto.UserResponse;
import com.mostafashaban.civilcourt.web.error.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Log in and read the current user.")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Log in and get a JWT",
            description = "The only endpoint that needs no token. Returns a token valid for 60 minutes; "
                    + "paste it into Authorize above to call everything else.")
    @ApiResponse(responseCode = "401", description = "Unknown username or wrong password",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "400", description = "Username or password missing",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Read the logged-in user's profile",
            description = "Returns the account behind the token, including its role.")
    public UserResponse me() {
        return authService.currentUser();
    }
}
