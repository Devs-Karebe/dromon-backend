package dromon.api.backend.modules.order.controller;

import dromon.api.backend.modules.order.cmds.ListOrdersCommand;

import dromon.api.backend.modules.order.dtos.*;
import dromon.api.backend.modules.order.enums.MealType;
import dromon.api.backend.modules.order.enums.OrderStatus;
import dromon.api.backend.modules.order.service.OrderService;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('SEGMENT_CLERK')")
    public ResponseEntity<OrderRes> create(

            @RequestHeader("Idempotency-Key")
            String idempotencyKey,

            @Valid @RequestBody
            CreateOrderReq request

    ) {

        var response = service.create(
                request, idempotencyKey
        );

        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .eTag("\"" + response.version() + "\"")
                .body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK', 'MANAGEMENT')")
    public ResponseEntity<Page<OrderRes>> findAll(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,

            @RequestParam(
                    name = "work_location_id",
                    required = false
            )
            UUID workLocationId,

            @RequestParam(
                    name = "meal_type",
                    required = false
            )
            MealType mealType,

            @RequestParam(required = false)
            OrderStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {

        return ResponseEntity.ok(
                service.list(
                        new ListOrdersCommand(
                                from,
                                to,
                                workLocationId,
                                mealType,
                                status,
                                page,
                                size
                        )
                )
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEAL_LEADER', 'SEGMENT_CLERK', 'MANAGEMENT')")
    public ResponseEntity<OrderRes> findById(
            @PathVariable UUID id
    ) {
        return versioned(service.findById(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<OrderRes> update(

            @PathVariable UUID id,

            @RequestHeader("If-Match")
            String ifMatch,

            @Valid @RequestBody
            UpdateOrderReq request

    ) {

        return versioned(
                service.update(
                        id,
                        parseVersion(ifMatch),
                        request
                )
        );
    }

    @PostMapping("/{id}/items/{itemId}/review")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<OrderRes> reviewItem(

            @PathVariable UUID id,
            @PathVariable UUID itemId,

            @RequestHeader("If-Match")
            String ifMatch,

            @Valid @RequestBody
            ReviewOrderItemReq request

    ) {

        return versioned(
                service.reviewItem(
                        id,
                        itemId,
                        parseVersion(ifMatch),
                        request
                )
        );
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<OrderRes> approve(

            @PathVariable UUID id,

            @RequestHeader("If-Match")
            String ifMatch

    ) {

        return versioned(
                service.approve(
                        id,
                        parseVersion(ifMatch)
                )
        );
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<OrderRes> reject(

            @PathVariable UUID id,

            @RequestHeader("If-Match")
            String ifMatch,

            @Valid @RequestBody
            RejectOrderReq request

    ) {

        return versioned(
                service.reject(
                        id,
                        parseVersion(ifMatch),
                        request
                )
        );
    }

    @PostMapping("/forward")
    @PreAuthorize("hasRole('MEAL_LEADER')")
    public ResponseEntity<ForwardOrdersRes> forward(

            @RequestHeader("Idempotency-Key")
            String idempotencyKey,

            @Valid @RequestBody
            ForwardOrdersReq request

    ) {

        return ResponseEntity.ok(
                service.forward(request, idempotencyKey)
        );
    }

    private ResponseEntity<OrderRes> versioned(
            OrderRes response
    ) {
        return ResponseEntity.ok()
                .eTag("\"" + response.version() + "\"")
                .body(response);
    }

    private long parseVersion(String ifMatch) {

        if (ifMatch == null
                || !ifMatch.matches("\"[0-9]+\"")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cabeçalho If-Match inválido."
            );
        }

        try {
            return Long.parseLong(
                    ifMatch.substring(
                            1,
                            ifMatch.length() - 1
                    )
            );

        } catch (NumberFormatException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Versão inválida."
            );
        }
    }
}