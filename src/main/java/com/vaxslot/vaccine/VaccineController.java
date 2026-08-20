package com.vaxslot.vaccine;

import com.vaxslot.common.ApiResponse;
import com.vaxslot.common.PageResponse;
import com.vaxslot.vaccine.dto.VaccineRequest;
import com.vaxslot.vaccine.dto.VaccineResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vaccines")
@RequiredArgsConstructor
@Tag(name = "Vaccine Catalog", description = "Endpoints for managing vaccine catalog and eligibility")
public class VaccineController {

    private final VaccineService vaccineService;

    @GetMapping
    @Operation(summary = "Search and filter vaccine catalog")
    public ResponseEntity<ApiResponse<PageResponse<VaccineResponse>>> getVaccines(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) VaccineStatus status,
            Pageable pageable) {
        PageResponse<VaccineResponse> response = vaccineService.searchVaccines(name, minAge, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vaccine details by ID")
    public ResponseEntity<ApiResponse<VaccineResponse>> getVaccineById(@PathVariable Long id) {
        VaccineResponse response = vaccineService.getVaccineById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new vaccine entry [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<VaccineResponse>> createVaccine(@Valid @RequestBody VaccineRequest request) {
        VaccineResponse response = vaccineService.createVaccine(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Vaccine created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update vaccine details [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<VaccineResponse>> updateVaccine(
            @PathVariable Long id,
            @Valid @RequestBody VaccineRequest request) {
        VaccineResponse response = vaccineService.updateVaccine(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Vaccine updated successfully"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update vaccine status [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<VaccineResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam VaccineStatus status) {
        VaccineResponse response = vaccineService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Vaccine status updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete vaccine [ADMIN ONLY]")
    public ResponseEntity<ApiResponse<Void>> deleteVaccine(@PathVariable Long id) {
        vaccineService.deleteVaccine(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Vaccine deleted successfully"));
    }
}
