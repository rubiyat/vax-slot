package com.vaxslot.appointment;

import com.vaxslot.appointment.dto.AppointmentResponse;
import com.vaxslot.appointment.dto.BookAppointmentRequest;
import com.vaxslot.appointment.dto.RescheduleRequest;
import com.vaxslot.audit.Auditable;
import com.vaxslot.common.PageResponse;
import com.vaxslot.exception.*;
import com.vaxslot.record.VaccinationRecord;
import com.vaxslot.record.VaccinationRecordRepository;
import com.vaxslot.slot.Slot;
import com.vaxslot.slot.SlotRepository;
import com.vaxslot.slot.SlotStatus;
import com.vaxslot.user.Dependent;
import com.vaxslot.user.DependentRepository;
import com.vaxslot.user.User;
import com.vaxslot.user.UserRepository;
import com.vaxslot.vaccine.Vaccine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final SlotRepository slotRepository;
    private final UserRepository userRepository;
    private final DependentRepository dependentRepository;
    private final VaccinationRecordRepository vaccinationRecordRepository;

    @Value("${app.appointment.cancellation-window-hours:2}")
    private int cancellationWindowHours;

    @Transactional
    @Auditable(action = "BOOK_APPOINTMENT", entity = "Appointment")
    public AppointmentResponse bookAppointment(Long userId, BookAppointmentRequest request) {
        // 1. Idempotency Check
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            var existing = appointmentRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                log.info("Idempotent request received. Returning existing appointment: {}", existing.get().getAppointmentNumber());
                return AppointmentResponse.from(existing.get());
            }
        }

        // 2. Fetch User and Optional Dependent
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Dependent dependent = null;
        if (request.getDependentId() != null) {
            dependent = dependentRepository.findByIdAndUserId(request.getDependentId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Dependent not found with id: " + request.getDependentId()));
        }

        // 3. Acquire Pessimistic Lock on Slot
        Slot slot = slotRepository.findByIdWithPessimisticLock(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + request.getSlotId()));

        if (slot.getStatus() != SlotStatus.AVAILABLE || slot.getBookedCount() >= slot.getTotalCapacity()) {
            throw new SlotFullException("Selected slot is full or unavailable.");
        }

        Vaccine vaccine = slot.getVaccine();

        // 4. Dose Sequencing Enforcement
        int doseNumber = determineDoseNumber(user.getId(), vaccine);

        // 5. Update Slot Capacity
        slot.setBookedCount(slot.getBookedCount() + 1);
        if (slot.getBookedCount() >= slot.getTotalCapacity()) {
            slot.setStatus(SlotStatus.FULL);
        }
        slot.setUpdatedAt(LocalDateTime.now());
        slotRepository.save(slot);

        // 6. Create Appointment
        String appointmentNumber = "VAX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String qrData = "VAXSLOT:" + appointmentNumber + ":" + user.getEmail() + ":" + slot.getSlotDate();

        Appointment appointment = Appointment.builder()
                .appointmentNumber(appointmentNumber)
                .user(user)
                .dependent(dependent)
                .slot(slot)
                .vaccine(vaccine)
                .center(slot.getCenter())
                .doseNumber(doseNumber)
                .status(AppointmentStatus.BOOKED)
                .qrCodeData(qrData)
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        appointment = appointmentRepository.save(appointment);
        log.info("Successfully booked appointment {} for user {} at slot {}", appointmentNumber, userId, slot.getId());
        return AppointmentResponse.from(appointment);
    }

    private int determineDoseNumber(Long userId, Vaccine vaccine) {
        List<Appointment> completedApps = appointmentRepository.findCompletedAppointmentsForUserAndVaccine(userId, vaccine.getId());
        int completedDoses = completedApps.size();

        if (completedDoses >= vaccine.getRequiredDoses()) {
            throw new InvalidDoseSequenceException("Patient has already completed all " + vaccine.getRequiredDoses() + " required doses for " + vaccine.getName());
        }

        if (completedDoses > 0) {
            Appointment lastDose = completedApps.get(0);
            LocalDateTime lastDoseDate = lastDose.getVaccinatedTime() != null ? lastDose.getVaccinatedTime() : lastDose.getCreatedAt();
            long daysSinceLastDose = ChronoUnit.DAYS.between(lastDoseDate.toLocalDate(), LocalDate.now());

            if (daysSinceLastDose < vaccine.getIntervalDays()) {
                long daysRemaining = vaccine.getIntervalDays() - daysSinceLastDose;
                throw new InvalidDoseSequenceException("Required interval for 2nd dose is " + vaccine.getIntervalDays() + " days. Please wait " + daysRemaining + " more day(s).");
            }
        }

        return completedDoses + 1;
    }

    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> getMyAppointments(Long userId, Pageable pageable) {
        Page<AppointmentResponse> page = appointmentRepository.findByUserId(userId, pageable)
                .map(AppointmentResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return AppointmentResponse.from(appointment);
    }

    @Transactional
    @Auditable(action = "CANCEL_APPOINTMENT", entity = "Appointment")
    public AppointmentResponse cancelAppointment(Long userId, Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        if (!appointment.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to cancel this appointment");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED || appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new CancellationPolicyException("Cannot cancel an appointment with status: " + appointment.getStatus());
        }

        // Check cancellation window
        LocalDateTime slotStart = LocalDateTime.of(appointment.getSlot().getSlotDate(), appointment.getSlot().getStartTime());
        if (LocalDateTime.now().plusHours(cancellationWindowHours).isAfter(slotStart)) {
            throw new CancellationPolicyException("Appointments cannot be cancelled less than " + cancellationWindowHours + " hours before the slot start time.");
        }

        // Release slot capacity
        Slot slot = appointment.getSlot();
        slot.setBookedCount(Math.max(0, slot.getBookedCount() - 1));
        if (slot.getStatus() == SlotStatus.FULL && slot.getBookedCount() < slot.getTotalCapacity()) {
            slot.setStatus(SlotStatus.AVAILABLE);
        }
        slotRepository.save(slot);

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setUpdatedAt(LocalDateTime.now());
        appointment = appointmentRepository.save(appointment);

        return AppointmentResponse.from(appointment);
    }

    @Transactional
    @Auditable(action = "RESCHEDULE_APPOINTMENT", entity = "Appointment")
    public AppointmentResponse rescheduleAppointment(Long userId, Long appointmentId, RescheduleRequest request) {
        cancelAppointment(userId, appointmentId);

        BookAppointmentRequest bookReq = new BookAppointmentRequest();
        bookReq.setSlotId(request.getNewSlotId());
        return bookAppointment(userId, bookReq);
    }

    @Transactional
    @Auditable(action = "CHECKIN_APPOINTMENT", entity = "Appointment")
    public AppointmentResponse checkIn(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setCheckInTime(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        appointment = appointmentRepository.save(appointment);
        return AppointmentResponse.from(appointment);
    }

    @Transactional
    @Auditable(action = "COMPLETE_APPOINTMENT", entity = "Appointment")
    public AppointmentResponse markVaccinated(Long appointmentId, String administeredBy, String batchNumber) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setVaccinatedTime(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        appointment = appointmentRepository.save(appointment);

        // Generate Vaccination Record
        String certNumber = "CERT-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        VaccinationRecord record = VaccinationRecord.builder()
                .appointment(appointment)
                .user(appointment.getUser())
                .dependent(appointment.getDependent())
                .vaccine(appointment.getVaccine())
                .center(appointment.getCenter())
                .doseNumber(appointment.getDoseNumber())
                .totalDoses(appointment.getVaccine().getRequiredDoses())
                .vaccinatedAt(appointment.getVaccinatedTime())
                .administeredBy(administeredBy != null ? administeredBy : "Staff")
                .batchNumber(batchNumber != null ? batchNumber : "BATCH-001")
                .certNumber(certNumber)
                .build();

        vaccinationRecordRepository.save(record);
        log.info("Generated vaccination record & cert number {} for appointment {}", certNumber, appointmentId);

        return AppointmentResponse.from(appointment);
    }
}
