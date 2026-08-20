package com.vaxslot.record;

import com.vaxslot.audit.Auditable;
import com.vaxslot.exception.ResourceNotFoundException;
import com.vaxslot.record.dto.CertificateVerificationResponse;
import com.vaxslot.record.dto.VaccinationRecordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final VaccinationRecordRepository recordRepository;
    private final CertificateRepository certificateRepository;
    private final PdfCertificateService pdfCertificateService;

    @Transactional(readOnly = true)
    public List<VaccinationRecordResponse> getMyRecords(Long userId) {
        return recordRepository.findByUserId(userId).stream()
                .map(VaccinationRecordResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VaccinationRecordResponse getRecordById(Long id) {
        VaccinationRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination record not found with id: " + id));
        return VaccinationRecordResponse.from(record);
    }

    @Transactional
    @Auditable(action = "DOWNLOAD_CERTIFICATE", entity = "Certificate")
    public byte[] downloadCertificatePdf(Long recordId) throws IOException {
        VaccinationRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination record not found with id: " + recordId));

        Certificate cert = certificateRepository.findByCertNumber(record.getCertNumber())
                .orElseGet(() -> {
                    Certificate newCert = Certificate.builder()
                            .certNumber(record.getCertNumber())
                            .record(record)
                            .user(record.getUser())
                            .digitalSignature("SHA256withRSA:" + System.currentTimeMillis())
                            .downloadCount(0)
                            .build();
                    return certificateRepository.save(newCert);
                });

        cert.setDownloadCount(cert.getDownloadCount() + 1);
        certificateRepository.save(cert);

        return pdfCertificateService.generateCertificatePdf(record);
    }

    @Transactional(readOnly = true)
    public CertificateVerificationResponse verifyCertificate(String certNumber) {
        VaccinationRecord record = recordRepository.findByCertNumber(certNumber)
                .orElseThrow(() -> new ResourceNotFoundException("No valid certificate found with number: " + certNumber));

        String patientName = record.getDependent() != null ? record.getDependent().getFullName() : record.getUser().getFullName();

        return CertificateVerificationResponse.builder()
                .valid(true)
                .certNumber(record.getCertNumber())
                .patientName(patientName)
                .vaccineName(record.getVaccine().getName())
                .doseNumber(record.getDoseNumber())
                .totalDoses(record.getTotalDoses())
                .centerName(record.getCenter().getName())
                .vaccinatedAt(record.getVaccinatedAt())
                .digitalSignature("VERIFIED_VAXSLOT_SECURE_TOKEN_" + record.getId())
                .build();
    }
}
