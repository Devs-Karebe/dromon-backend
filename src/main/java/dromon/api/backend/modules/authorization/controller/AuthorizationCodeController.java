package dromon.api.backend.modules.authorization.controller;

import dromon.api.backend.modules.authorization.dtos.AuthorizationCodeRes;
import dromon.api.backend.modules.authorization.dtos.GenerateAuthorizationCodeReq;
import dromon.api.backend.modules.authorization.dtos.GeneratedAuthorizationCodeRes;
import dromon.api.backend.modules.authorization.enums.PeriodKind;
import dromon.api.backend.modules.authorization.service.AuthorizationCodeService;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/authorization-codes")
@PreAuthorize("hasRole('MEAL_LEADER')")
public class AuthorizationCodeController {

    private final AuthorizationCodeService service;

    public AuthorizationCodeController(
            AuthorizationCodeService service
    ) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<GeneratedAuthorizationCodeRes> generate(
            @Valid @RequestBody GenerateAuthorizationCodeReq request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(service.generate(request));
    }

    @GetMapping
    public ResponseEntity<Page<AuthorizationCodeRes>> findAll(

            @RequestParam(required = false)
            PeriodKind periodKind,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {

        return ResponseEntity.ok(
                service.list(periodKind, page, size)
        );
    }

    @PostMapping("/{id}/revoke")
    public ResponseEntity<Void> revoke(
            @PathVariable UUID id
    ) {

        service.revoke(id);

        return ResponseEntity.noContent().build();
    }
}