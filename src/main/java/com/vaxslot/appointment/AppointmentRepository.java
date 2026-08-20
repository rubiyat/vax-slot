package com.vaxslot.appointment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Optional<Appointment> findByAppointmentNumber(String appointmentNumber);
    Optional<Appointment> findByIdempotencyKey(String idempotencyKey);

    Page<Appointment> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE " +
           "a.user.id = :userId AND " +
           "a.vaccine.id = :vaccineId AND " +
           "a.status = 'COMPLETED' " +
           "ORDER BY a.doseNumber DESC")
    List<Appointment> findCompletedAppointmentsForUserAndVaccine(
            @Param("userId") Long userId,
            @Param("vaccineId") Long vaccineId);

    @Query("SELECT a FROM Appointment a WHERE " +
           "(:centerId IS NULL OR a.center.id = :centerId) AND " +
           "(:status IS NULL OR a.status = :status)")
    Page<Appointment> findAllAppointments(
            @Param("centerId") Long centerId,
            @Param("status") AppointmentStatus status,
            Pageable pageable);

    List<Appointment> findByStatusAndSlotSlotDateBefore(AppointmentStatus status, java.time.LocalDate date);
}
