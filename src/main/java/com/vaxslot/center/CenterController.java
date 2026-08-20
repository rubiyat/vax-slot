package com.vaxslot.center;

import com.vaxslot.center.dto.CenterRequest;
import com.vaxslot.center.dto.CenterResponse;
import com.vaxslot.center.dto.CenterVaccineResponse;
import com.vaxslot.common.ApiResponse;
import com.vaxslot.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/centers")
@RequiredArgsConstructor
@Tag(name = "Center / Venue Management", description = "Endpoints for vaccination center CRUD and inventory")
public class CenterController {

    private final CenterService centerService;

    @GetMapping
    @Operation(summary = "Search vaccination centers by city/district")
    public ResponseEntity<ApiResponse<PageResponse<CenterResponse>>> getCenters(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) CenterStatus status,
            Pageable pageable) {
        PageResponse<CenterResponse> response = centerService.searchCenters(city, district, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get center details by ID")
    public ResponseEntity<ApiResponse<CenterResponse>> getCenterById(@PathVariable Long id) {
        CenterResponse response = centerService.getCenterById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create vaccination center [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<CenterResponse>> createCenter(@Valid @RequestBody CenterRequest request) {
        CenterResponse response = centerService.createCenter(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Center created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update vaccination center details [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<CenterResponse>> updateCenter(
            @PathVariable Long id,
            @Valid @RequestBody CenterRequest request) {
        CenterResponse response = centerService.updateCenter(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Center updated successfully"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update center status [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<CenterResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam CenterStatus status) {
        CenterResponse response = centerService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Center status updated successfully"));
    }

    @GetMapping("/{id}/vaccines")
    @Operation(summary = "Get vaccines available at a center")
    public ResponseEntity<ApiResponse<List<CenterVaccineResponse>>> getCenterVaccines(@PathVariable Long id) {
        List<CenterVaccineResponse> vaccines = centerService.getCenterVaccines(id);
        return ResponseEntity.ok(ApiResponse.success(vaccines));
    }

    @PostMapping("/{id}/vaccines")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign vaccine to center with inventory [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<CenterVaccineResponse>> addVaccineToCenter(
            @PathVariable Long id,
            @RequestParam Long vaccineId,
            @RequestParam int stockQuantity) {
        CenterVaccineResponse response = centerService.addVaccineToCenter(id, vaccineId, stockQuantity);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Vaccine assigned to center successfully"));
    }

    @DeleteMapping("/{id}/vaccines/{vaccineId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove vaccine from center [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<Void>> removeVaccineFromCenter(
            @PathVariable Long id,
            @PathVariable Long vaccineId) {
        centerService.removeVaccineFromCenter(id, vaccineId);
        return ResponseEntity.ok(ApiResponse.success(null, "Vaccine removed from center successfully"));
    }
}
