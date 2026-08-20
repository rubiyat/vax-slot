package com.vaxslot.slot;

import com.vaxslot.audit.Auditable;
import com.vaxslot.center.Center;
import com.vaxslot.center.CenterRepository;
import com.vaxslot.common.PageResponse;
import com.vaxslot.exception.ResourceNotFoundException;
import com.vaxslot.slot.dto.BulkSlotRequest;
import com.vaxslot.slot.dto.SlotRequest;
import com.vaxslot.slot.dto.SlotResponse;
import com.vaxslot.vaccine.Vaccine;
import com.vaxslot.vaccine.VaccineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final SlotRepository slotRepository;
    private final CenterRepository centerRepository;
    private final VaccineRepository vaccineRepository;

    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long centerId, Long vaccineId, LocalDate date) {
        return slotRepository.findAvailableSlots(centerId, vaccineId, date).stream()
                .map(SlotResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<SlotResponse> getAllSlots(Long centerId, Long vaccineId, LocalDate date, Pageable pageable) {
        Page<SlotResponse> page = slotRepository.findAllSlots(centerId, vaccineId, date, pageable)
                .map(SlotResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public SlotResponse getSlotById(Long id) {
        Slot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + id));
        return SlotResponse.from(slot);
    }

    @Transactional
    @Auditable(action = "CREATE_SLOT", entity = "Slot")
    public SlotResponse createSlot(SlotRequest request) {
        Center center = centerRepository.findById(request.getCenterId())
                .orElseThrow(() -> new ResourceNotFoundException("Center not found with id: " + request.getCenterId()));

        Vaccine vaccine = vaccineRepository.findById(request.getVaccineId())
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + request.getVaccineId()));

        Slot slot = Slot.builder()
                .center(center)
                .vaccine(vaccine)
                .slotDate(request.getSlotDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .totalCapacity(request.getTotalCapacity())
                .bookedCount(0)
                .status(SlotStatus.AVAILABLE)
                .build();

        slot = slotRepository.save(slot);
        return SlotResponse.from(slot);
    }

    @Transactional
    @Auditable(action = "BULK_CREATE_SLOTS", entity = "Slot")
    public List<SlotResponse> bulkCreateSlots(BulkSlotRequest request) {
        Center center = centerRepository.findById(request.getCenterId())
                .orElseThrow(() -> new ResourceNotFoundException("Center not found with id: " + request.getCenterId()));

        Vaccine vaccine = vaccineRepository.findById(request.getVaccineId())
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + request.getVaccineId()));

        List<Slot> createdSlots = new ArrayList<>();
        LocalDate currentDate = request.getStartDate();

        while (!currentDate.isAfter(request.getEndDate())) {
            LocalTime currentTime = request.getStartTime();
            while (currentTime.plusMinutes(request.getSlotDurationMinutes()).isBefore(request.getEndTime()) ||
                   currentTime.plusMinutes(request.getSlotDurationMinutes()).equals(request.getEndTime())) {

                LocalTime slotEndTime = currentTime.plusMinutes(request.getSlotDurationMinutes());
                Slot slot = Slot.builder()
                        .center(center)
                        .vaccine(vaccine)
                        .slotDate(currentDate)
                        .startTime(currentTime)
                        .endTime(slotEndTime)
                        .totalCapacity(request.getCapacityPerSlot())
                        .bookedCount(0)
                        .status(SlotStatus.AVAILABLE)
                        .build();

                createdSlots.add(slot);
                currentTime = slotEndTime;
            }
            currentDate = currentDate.plusDays(1);
        }

        List<Slot> savedSlots = slotRepository.saveAll(createdSlots);
        return savedSlots.stream().map(SlotResponse::from).collect(Collectors.toList());
    }

    @Transactional
    @Auditable(action = "CANCEL_SLOT", entity = "Slot")
    public SlotResponse cancelSlot(Long id) {
        Slot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + id));

        slot.setStatus(SlotStatus.CANCELLED);
        slot.setUpdatedAt(LocalDateTime.now());
        slot = slotRepository.save(slot);
        return SlotResponse.from(slot);
    }
}
