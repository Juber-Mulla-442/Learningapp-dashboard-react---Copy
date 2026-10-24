package com.learningapp.controller;

import com.learningapp.dto.AuthRequest;
import com.learningapp.dto.AuthResponse;
import com.learningapp.dto.CurrentUserResponse;
import com.learningapp.dto.ForgotPasswordRequest;
import com.learningapp.dto.RegisterRequest;
import com.learningapp.dto.ResetPasswordRequest;
import com.learningapp.service.AuthService;
import com.learningapp.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Signing in, signing up and recovering a password")
public class AuthController extends BaseController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Sign in", description = "Returns the token to send in the Authorization header")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The sign in succeeded"),
            @ApiResponse(responseCode = "401", description = "The username or the password is wrong",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        return ok(authService.login(authRequest));
    }

    @PostMapping("/register")
    @SecurityRequirements
    @Operation(summary = "Sign up", description = "Creates a user and returns a token for the new account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The account was created"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "409", description = "The username or the email is already in use",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ok(authService.register(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Read the signed in user", description = "Returns the account the token belongs to")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The account was returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<CurrentUserResponse> currentUser(@AuthenticationPrincipal UserDetails userDetails) {
        return ok(authService.getCurrentUser(userDetails.getUsername()));
    }

    /**
     * Starts the password recovery flow. The response never reveals whether the email is
     * registered, so the endpoint cannot be used to enumerate accounts.
     */
    @PostMapping("/forgot-password")
    @SecurityRequirements
    @Operation(summary = "Request a password reset",
            description = "Sends a reset link to the address. The response is the same whether or not the address is registered.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The request was accepted"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request);
        return ok(Map.of(
                "message", "If an account exists for that email, a password reset link has been sent."));
    }

    @PostMapping("/reset-password")
    @SecurityRequirements
    @Operation(summary = "Reset a password",
            description = "Sets a new password for the account owning the reset token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The password was reset"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "The reset link is not valid")
    })
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
        return ok(Map.of("message", "Your password has been reset. You can sign in now."));
    }
}
