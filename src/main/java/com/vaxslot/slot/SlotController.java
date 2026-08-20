package com.vaxslot.slot;

import com.vaxslot.common.ApiResponse;
import com.vaxslot.common.PageResponse;
import com.vaxslot.slot.dto.BulkSlotRequest;
import com.vaxslot.slot.dto.SlotRequest;
import com.vaxslot.slot.dto.SlotResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/slots")
@RequiredArgsConstructor
@Tag(name = "Slot Management", description = "Endpoints for slot generation, search, and capacity management")
public class SlotController {

    private final SlotService slotService;

    @GetMapping("/available")
    @Operation(summary = "Get available slots with remaining capacity")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> getAvailableSlots(
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) Long vaccineId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<SlotResponse> slots = slotService.getAvailableSlots(centerId, vaccineId, date);
        return ResponseEntity.ok(ApiResponse.success(slots));
    }

    @GetMapping
    @Operation(summary = "Get all slots paginated")
    public ResponseEntity<ApiResponse<PageResponse<SlotResponse>>> getAllSlots(
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) Long vaccineId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Pageable pageable) {
        PageResponse<SlotResponse> response = slotService.getAllSlots(centerId, vaccineId, date, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get slot by ID")
    public ResponseEntity<ApiResponse<SlotResponse>> getSlotById(@PathVariable Long id) {
        SlotResponse response = slotService.getSlotById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Create single time slot [ADMIN/STAFF]")
    public ResponseEntity<ApiResponse<SlotResponse>> createSlot(@Valid @RequestBody SlotRequest request) {
        SlotResponse response = slotService.createSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Slot created successfully"));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Bulk generate time slots for date range [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> bulkCreateSlots(@Valid @RequestBody BulkSlotRequest request) {
        List<SlotResponse> response = slotService.bulkCreateSlots(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Slots generated successfully"));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cancel a slot [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<SlotResponse>> cancelSlot(@PathVariable Long id) {
        SlotResponse response = slotService.cancelSlot(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Slot cancelled successfully"));
    }
}
