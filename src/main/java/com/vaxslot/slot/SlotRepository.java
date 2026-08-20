package com.vaxslot.slot;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findByIdWithPessimisticLock(@Param("id") Long id);

    @Query("SELECT s FROM Slot s WHERE " +
           "(:centerId IS NULL OR s.center.id = :centerId) AND " +
           "(:vaccineId IS NULL OR s.vaccine.id = :vaccineId) AND " +
           "(:date IS NULL OR s.slotDate = :date) AND " +
           "(s.status = 'AVAILABLE' AND s.bookedCount < s.totalCapacity)")
    List<Slot> findAvailableSlots(
            @Param("centerId") Long centerId,
            @Param("vaccineId") Long vaccineId,
            @Param("date") LocalDate date);

    @Query("SELECT s FROM Slot s WHERE " +
           "(:centerId IS NULL OR s.center.id = :centerId) AND " +
           "(:vaccineId IS NULL OR s.vaccine.id = :vaccineId) AND " +
           "(:date IS NULL OR s.slotDate = :date)")
    Page<Slot> findAllSlots(
            @Param("centerId") Long centerId,
            @Param("vaccineId") Long vaccineId,
            @Param("date") LocalDate date,
            Pageable pageable);

    List<Slot> findBySlotDateBeforeAndStatus(LocalDate date, SlotStatus status);
}
