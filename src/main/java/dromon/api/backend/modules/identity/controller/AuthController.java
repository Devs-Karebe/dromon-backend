package dromon.api.backend.modules.identity.controller;

import dromon.api.backend.modules.identity.dtos.ChangePasswordReq;
import dromon.api.backend.modules.identity.dtos.CurrentUserRes;
import dromon.api.backend.modules.identity.dtos.LoginUserReq;
import dromon.api.backend.modules.identity.dtos.LoginUserRes;
import dromon.api.backend.modules.identity.service.IdentityService;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final IdentityService identityService;

    public AuthController(IdentityService identityService) {
        this.identityService = identityService;
    }

    @PostMapping("/login")
    @Operation(security = {})
    public ResponseEntity<LoginUserRes> login(
            @Valid @RequestBody LoginUserReq request
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(identityService.login(request));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CurrentUserRes> me() {

        return ResponseEntity.ok(
                identityService.getCurrentUser()
        );
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordReq request
    ) {
        identityService.changePassword(request);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> logout() {

        identityService.logout();

        return ResponseEntity.noContent().build();
    }
}