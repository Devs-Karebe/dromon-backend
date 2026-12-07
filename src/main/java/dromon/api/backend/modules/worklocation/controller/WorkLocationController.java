package dromon.api.backend.modules.worklocation.controller;

import dromon.api.backend.modules.worklocation.dtos.*;
import dromon.api.backend.modules.worklocation.service.WorkLocationService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/work-locations")
public class WorkLocationController {

    private final WorkLocationService workLocationService;

    public WorkLocationController(
            WorkLocationService workLocationService
    ) {
        this.workLocationService = workLocationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<WorkLocationRes> create(
            @Valid @RequestBody CreateWorkLocationReq request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(workLocationService.createWorkLocation(request));
    }

    @PostMapping("/batch")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<CreateWorkLocationBatchRes> createBatch(
            @Valid @RequestBody CreateWorkLocationBatchReq request
    ) {
        return ResponseEntity.ok(
                workLocationService.createWorkLocationsBatch(request)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK', 'MANAGEMENT')")
    public ResponseEntity<Page<WorkLocationRes>> findAll(

            @RequestParam(required = false)
            String name,

            @RequestParam(required = false)
            Boolean active,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {
        return ResponseEntity.ok(
                workLocationService.listWorkLocations(
                        name,
                        active,
                        page,
                        size
                )
        );
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWorkLocationReq request
    ) {

        workLocationService.updateWorkLocation(id, request);

        return ResponseEntity.noContent().build();
    }
}