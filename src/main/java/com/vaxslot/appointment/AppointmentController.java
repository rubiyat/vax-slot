package com.vaxslot.appointment;

import com.vaxslot.appointment.dto.AppointmentResponse;
import com.vaxslot.appointment.dto.BookAppointmentRequest;
import com.vaxslot.appointment.dto.RescheduleRequest;
import com.vaxslot.common.ApiResponse;
import com.vaxslot.common.PageResponse;
import com.vaxslot.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment Module", description = "Endpoints for booking, rescheduling, check-in, and completing vaccinations")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @Operation(summary = "Book vaccination appointment (Atomic slot lock + dose sequencing)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookAppointmentRequest request) {
        AppointmentResponse response = appointmentService.bookAppointment(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Appointment booked successfully"));
    }

    @GetMapping("/me")
    @Operation(summary = "Get user's appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getMyAppointments(
            @AuthenticationPrincipal UserPrincipal principal,
            Pageable pageable) {
        PageResponse<AppointmentResponse> response = appointmentService.getMyAppointments(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get appointment details by ID")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointmentById(@PathVariable Long id) {
        AppointmentResponse response = appointmentService.getAppointmentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        AppointmentResponse response = appointmentService.cancelAppointment(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment cancelled successfully"));
    }

    @PatchMapping("/{id}/reschedule")
    @Operation(summary = "Reschedule appointment to new slot")
    public ResponseEntity<ApiResponse<AppointmentResponse>> rescheduleAppointment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody RescheduleRequest request) {
        AppointmentResponse response = appointmentService.rescheduleAppointment(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment rescheduled successfully"));
    }

    @PatchMapping("/{id}/check-in")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @Operation(summary = "Check-in patient at vaccination center [STAFF/ADMIN]")
    public ResponseEntity<ApiResponse<AppointmentResponse>> checkIn(@PathVariable Long id) {
        AppointmentResponse response = appointmentService.checkIn(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Patient checked in successfully"));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @Operation(summary = "Mark vaccination completed and issue record [STAFF/ADMIN]")
    public ResponseEntity<ApiResponse<AppointmentResponse>> completeVaccination(
            @PathVariable Long id,
            @RequestParam(required = false) String administeredBy,
            @RequestParam(required = false) String batchNumber) {
        AppointmentResponse response = appointmentService.markVaccinated(id, administeredBy, batchNumber);
        return ResponseEntity.ok(ApiResponse.success(response, "Vaccination completed and record issued successfully"));
    }
}
