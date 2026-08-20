package com.vaxslot.admin;

import com.vaxslot.admin.dto.DashboardStatsResponse;
import com.vaxslot.appointment.AppointmentRepository;
import com.vaxslot.appointment.AppointmentStatus;
import com.vaxslot.appointment.dto.AppointmentResponse;
import com.vaxslot.audit.AuditLog;
import com.vaxslot.audit.AuditLogRepository;
import com.vaxslot.center.CenterRepository;
import com.vaxslot.common.ApiResponse;
import com.vaxslot.common.PageResponse;
import com.vaxslot.slot.SlotRepository;
import com.vaxslot.user.UserRepository;
import com.vaxslot.user.UserStatus;
import com.vaxslot.user.dto.UserProfileResponse;
import com.vaxslot.vaccine.VaccineRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin Module", description = "Endpoints for platform statistics, user management, appointment overview, and audit viewer")
public class AdminController {

    private final UserRepository userRepository;
    private final CenterRepository centerRepository;
    private final VaccineRepository vaccineRepository;
    private final SlotRepository slotRepository;
    private final AppointmentRepository appointmentRepository;
    private final AuditLogRepository auditLogRepository;

    @GetMapping("/dashboard/stats")
    @Operation(summary = "Get system dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        DashboardStatsResponse stats = DashboardStatsResponse.builder()
                .totalUsers(userRepository.count())
                .totalCenters(centerRepository.count())
                .totalVaccines(vaccineRepository.count())
                .totalSlots(slotRepository.count())
                .totalAppointments(appointmentRepository.count())
                .completedAppointments(appointmentRepository.findAllAppointments(null, AppointmentStatus.COMPLETED, Pageable.unpaged()).getTotalElements())
                .cancelledAppointments(appointmentRepository.findAllAppointments(null, AppointmentStatus.CANCELLED, Pageable.unpaged()).getTotalElements())
                .noShowAppointments(appointmentRepository.findAllAppointments(null, AppointmentStatus.NO_SHOW, Pageable.unpaged()).getTotalElements())
                .build();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/users")
    @Operation(summary = "List all registered users paginated")
    public ResponseEntity<ApiResponse<PageResponse<UserProfileResponse>>> getUsers(Pageable pageable) {
        Page<UserProfileResponse> page = userRepository.findAll(pageable).map(UserProfileResponse::from);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(page)));
    }

    @PatchMapping("/users/{id}/status")
    @Operation(summary = "Toggle user status (ACTIVE, SUSPENDED, INACTIVE)")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateUserStatus(@PathVariable Long id, @RequestParam UserStatus status) {
        var user = userRepository.findById(id).orElseThrow();
        user.setStatus(status);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success(UserProfileResponse.from(user), "User status updated"));
    }

    @GetMapping("/appointments")
    @Operation(summary = "Overview of all system appointments across centers")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getAllAppointments(
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) AppointmentStatus status,
            Pageable pageable) {
        Page<AppointmentResponse> page = appointmentRepository.findAllAppointments(centerId, status, pageable)
                .map(AppointmentResponse::from);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(page)));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "View immutable audit logs")
    public ResponseEntity<ApiResponse<PageResponse<AuditLog>>> getAuditLogs(Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findAll(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(page)));
    }
}
