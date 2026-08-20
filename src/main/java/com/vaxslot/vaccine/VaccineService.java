package com.vaxslot.vaccine;

import com.vaxslot.audit.Auditable;
import com.vaxslot.common.PageResponse;
import com.vaxslot.exception.DuplicateResourceException;
import com.vaxslot.exception.ResourceNotFoundException;
import com.vaxslot.vaccine.dto.VaccineRequest;
import com.vaxslot.vaccine.dto.VaccineResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VaccineService {

    private final VaccineRepository vaccineRepository;

    @Transactional(readOnly = true)
    public PageResponse<VaccineResponse> searchVaccines(String name, Integer minAge, VaccineStatus status, Pageable pageable) {
        Page<VaccineResponse> page = vaccineRepository.searchVaccines(name, minAge, status, pageable)
                .map(VaccineResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public VaccineResponse getVaccineById(Long id) {
        Vaccine vaccine = vaccineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + id));
        return VaccineResponse.from(vaccine);
    }

    @Transactional
    @Auditable(action = "CREATE_VACCINE", entity = "Vaccine")
    public VaccineResponse createVaccine(VaccineRequest request) {
        if (vaccineRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Vaccine name already exists: " + request.getName());
        }

        Vaccine vaccine = Vaccine.builder()
                .name(request.getName())
                .manufacturer(request.getManufacturer())
                .requiredDoses(request.getRequiredDoses())
                .intervalDays(request.getIntervalDays())
                .minAge(request.getMinAge())
                .maxAge(request.getMaxAge())
                .targetGender(request.getTargetGender())
                .status(request.getStatus() != null ? request.getStatus() : VaccineStatus.ACTIVE)
                .build();

        vaccine = vaccineRepository.save(vaccine);
        return VaccineResponse.from(vaccine);
    }

    @Transactional
    @Auditable(action = "UPDATE_VACCINE", entity = "Vaccine")
    public VaccineResponse updateVaccine(Long id, VaccineRequest request) {
        Vaccine vaccine = vaccineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + id));

        vaccine.setName(request.getName());
        vaccine.setManufacturer(request.getManufacturer());
        vaccine.setRequiredDoses(request.getRequiredDoses());
        vaccine.setIntervalDays(request.getIntervalDays());
        vaccine.setMinAge(request.getMinAge());
        vaccine.setMaxAge(request.getMaxAge());
        vaccine.setTargetGender(request.getTargetGender());
        if (request.getStatus() != null) {
            vaccine.setStatus(request.getStatus());
        }
        vaccine.setUpdatedAt(LocalDateTime.now());

        vaccine = vaccineRepository.save(vaccine);
        return VaccineResponse.from(vaccine);
    }

    @Transactional
    @Auditable(action = "UPDATE_VACCINE_STATUS", entity = "Vaccine")
    public VaccineResponse updateStatus(Long id, VaccineStatus status) {
        Vaccine vaccine = vaccineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + id));

        vaccine.setStatus(status);
        vaccine.setUpdatedAt(LocalDateTime.now());
        vaccine = vaccineRepository.save(vaccine);
        return VaccineResponse.from(vaccine);
    }

    @Transactional
    @Auditable(action = "DELETE_VACCINE", entity = "Vaccine")
    public void deleteVaccine(Long id) {
        Vaccine vaccine = vaccineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + id));
        vaccineRepository.delete(vaccine);
    }
}
