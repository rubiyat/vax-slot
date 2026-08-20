package com.vaxslot.center;

import com.vaxslot.audit.Auditable;
import com.vaxslot.center.dto.CenterRequest;
import com.vaxslot.center.dto.CenterResponse;
import com.vaxslot.center.dto.CenterVaccineResponse;
import com.vaxslot.common.PageResponse;
import com.vaxslot.exception.ResourceNotFoundException;
import com.vaxslot.vaccine.Vaccine;
import com.vaxslot.vaccine.VaccineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CenterService {

    private final CenterRepository centerRepository;
    private final CenterVaccineRepository centerVaccineRepository;
    private final VaccineRepository vaccineRepository;

    @Transactional(readOnly = true)
    public PageResponse<CenterResponse> searchCenters(String city, String district, CenterStatus status, Pageable pageable) {
        Page<CenterResponse> page = centerRepository.searchCenters(city, district, status, pageable)
                .map(CenterResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public CenterResponse getCenterById(Long id) {
        Center center = centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Center not found with id: " + id));
        return CenterResponse.from(center);
    }

    @Transactional
    @Auditable(action = "CREATE_CENTER", entity = "Center")
    public CenterResponse createCenter(CenterRequest request) {
        Center center = Center.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .district(request.getDistrict())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .contactPhone(request.getContactPhone())
                .operatingHoursJson(request.getOperatingHoursJson())
                .maxDailyCapacity(request.getMaxDailyCapacity())
                .status(request.getStatus() != null ? request.getStatus() : CenterStatus.OPEN)
                .build();

        center = centerRepository.save(center);
        return CenterResponse.from(center);
    }

    @Transactional
    @Auditable(action = "UPDATE_CENTER", entity = "Center")
    public CenterResponse updateCenter(Long id, CenterRequest request) {
        Center center = centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Center not found with id: " + id));

        center.setName(request.getName());
        center.setAddress(request.getAddress());
        center.setCity(request.getCity());
        center.setDistrict(request.getDistrict());
        center.setLatitude(request.getLatitude());
        center.setLongitude(request.getLongitude());
        center.setContactPhone(request.getContactPhone());
        center.setOperatingHoursJson(request.getOperatingHoursJson());
        center.setMaxDailyCapacity(request.getMaxDailyCapacity());
        if (request.getStatus() != null) {
            center.setStatus(request.getStatus());
        }
        center.setUpdatedAt(LocalDateTime.now());

        center = centerRepository.save(center);
        return CenterResponse.from(center);
    }

    @Transactional
    @Auditable(action = "UPDATE_CENTER_STATUS", entity = "Center")
    public CenterResponse updateStatus(Long id, CenterStatus status) {
        Center center = centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Center not found with id: " + id));
        center.setStatus(status);
        center.setUpdatedAt(LocalDateTime.now());
        center = centerRepository.save(center);
        return CenterResponse.from(center);
    }

    @Transactional(readOnly = true)
    public List<CenterVaccineResponse> getCenterVaccines(Long centerId) {
        return centerVaccineRepository.findByCenterId(centerId).stream()
                .map(CenterVaccineResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    @Auditable(action = "ADD_CENTER_VACCINE", entity = "CenterVaccine")
    public CenterVaccineResponse addVaccineToCenter(Long centerId, Long vaccineId, int stockQuantity) {
        Center center = centerRepository.findById(centerId)
                .orElseThrow(() -> new ResourceNotFoundException("Center not found with id: " + centerId));

        Vaccine vaccine = vaccineRepository.findById(vaccineId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + vaccineId));

        CenterVaccine cv = centerVaccineRepository.findByCenterIdAndVaccineId(centerId, vaccineId)
                .orElse(CenterVaccine.builder()
                        .center(center)
                        .vaccine(vaccine)
                        .stockQuantity(0)
                        .build());

        cv.setStockQuantity(stockQuantity);
        cv = centerVaccineRepository.save(cv);
        return CenterVaccineResponse.from(cv);
    }

    @Transactional
    @Auditable(action = "REMOVE_CENTER_VACCINE", entity = "CenterVaccine")
    public void removeVaccineFromCenter(Long centerId, Long vaccineId) {
        centerVaccineRepository.deleteByCenterIdAndVaccineId(centerId, vaccineId);
    }
}
