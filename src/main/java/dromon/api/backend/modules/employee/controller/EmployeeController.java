package dromon.api.backend.modules.employee.controller;

import dromon.api.backend.modules.employee.dtos.CreateEmployeeReq;
import dromon.api.backend.modules.employee.dtos.CreateEmployeeBatchReq;
import dromon.api.backend.modules.employee.dtos.CreateEmployeeBatchRes;
import dromon.api.backend.modules.employee.dtos.EmployeeRes;
import dromon.api.backend.modules.employee.dtos.UpdateEmployeeReq;
import dromon.api.backend.modules.employee.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<EmployeeRes> create(
            @Valid @RequestBody CreateEmployeeReq request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(employeeService.createEmployee(request));
    }

    @PostMapping("/batch")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<CreateEmployeeBatchRes> createBatch(
            @Valid @RequestBody CreateEmployeeBatchReq request
    ) {

        return ResponseEntity.ok(
                employeeService.createEmployeesBatch(request)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK')")
    public ResponseEntity<Page<EmployeeRes>> findAll(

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
                employeeService.listEmployees(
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
            @Valid @RequestBody UpdateEmployeeReq request
    ) {

        employeeService.updateEmployee(id, request);

        return ResponseEntity.noContent().build();
    }
}