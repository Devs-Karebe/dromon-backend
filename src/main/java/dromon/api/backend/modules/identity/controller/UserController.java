package dromon.api.backend.modules.identity.controller;


import dromon.api.backend.modules.identity.dtos.CreateUserReq;
import dromon.api.backend.modules.identity.dtos.TemporaryPasswordRes;
import dromon.api.backend.modules.identity.dtos.UpdateUserReq;
import dromon.api.backend.modules.identity.dtos.UserRes;
import dromon.api.backend.modules.identity.service.IdentityService;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

        import java.util.UUID;

@RestController
@RequestMapping("/users")
@PreAuthorize("hasRole('MEAL_LEADER')")
public class UserController {

    private final IdentityService identityService;

    public UserController(IdentityService identityService) {
        this.identityService = identityService;
    }

    @PostMapping
    public ResponseEntity<TemporaryPasswordRes> create(
            @Valid @RequestBody CreateUserReq request
    ) {
        var response = identityService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    @GetMapping
    public ResponseEntity<Page<UserRes>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                identityService.listUsers(page, size)
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserReq request
    ) {
        identityService.updateUser(id, request);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<TemporaryPasswordRes> resetPassword(
            @PathVariable UUID id
    ) {
        var response = identityService.resetPassword(id);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}