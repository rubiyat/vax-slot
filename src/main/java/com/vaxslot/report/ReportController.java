package com.vaxslot.report;

import com.vaxslot.common.ApiResponse;
import com.vaxslot.report.dto.CoverageReportDto;
import com.vaxslot.report.dto.DailyBookingReportDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Reporting Module", description = "Endpoints for daily booking analytics, coverage reports, and CSV exports [ADMIN ONLY]")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/bookings")
    @Operation(summary = "Get daily booking report per center")
    public ResponseEntity<ApiResponse<List<DailyBookingReportDto>>> getDailyBookingReport(
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<DailyBookingReportDto> report = reportService.getDailyBookingReport(centerId, from, to);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/coverage")
    @Operation(summary = "Get vaccination coverage report")
    public ResponseEntity<ApiResponse<List<CoverageReportDto>>> getCoverageReport(
            @RequestParam(required = false) Long vaccineId) {
        List<CoverageReportDto> report = reportService.getCoverageReport(vaccineId);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/bookings/export")
    @Operation(summary = "Export daily booking report to CSV format")
    public ResponseEntity<String> exportBookingsCsv(
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<DailyBookingReportDto> report = reportService.getDailyBookingReport(centerId, from, to);
        String csv = reportService.generateCsvReport(report);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=vaxslot-booking-report.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv);
    }
}
