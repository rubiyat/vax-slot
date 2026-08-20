package com.vaxslot.record.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateVerificationResponse {
    private boolean valid;
    private String certNumber;
    private String patientName;
    private String vaccineName;
    private int doseNumber;
    private int totalDoses;
    private String centerName;
    private LocalDateTime vaccinatedAt;
    private String digitalSignature;
}
