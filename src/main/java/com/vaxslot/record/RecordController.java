package com.vaxslot.record;

import com.vaxslot.common.ApiResponse;
import com.vaxslot.record.dto.CertificateVerificationResponse;
import com.vaxslot.record.dto.VaccinationRecordResponse;
import com.vaxslot.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/records")
@RequiredArgsConstructor
@Tag(name = "Vaccination Record & Certificate", description = "Endpoints for dose history, PDF certificate generation, and verification")
public class RecordController {

    private final RecordService recordService;

    @GetMapping("/me")
    @Operation(summary = "Get current user's vaccination history")
    public ResponseEntity<ApiResponse<List<VaccinationRecordResponse>>> getMyRecords(@AuthenticationPrincipal UserPrincipal principal) {
        List<VaccinationRecordResponse> records = recordService.getMyRecords(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vaccination record details")
    public ResponseEntity<ApiResponse<VaccinationRecordResponse>> getRecordById(@PathVariable Long id) {
        VaccinationRecordResponse response = recordService.getRecordById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/certificate")
    @Operation(summary = "Download official PDF vaccination certificate")
    public ResponseEntity<byte[]> downloadCertificate(@PathVariable Long id) throws IOException {
        byte[] pdfBytes = recordService.downloadCertificatePdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=vaxslot-certificate-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/verify/{certNumber}")
    @Operation(summary = "Public endpoint to verify certificate authenticity")
    public ResponseEntity<ApiResponse<CertificateVerificationResponse>> verifyCertificate(@PathVariable String certNumber) {
        CertificateVerificationResponse response = recordService.verifyCertificate(certNumber);
        return ResponseEntity.ok(ApiResponse.success(response, "Certificate verified successfully"));
    }
}
