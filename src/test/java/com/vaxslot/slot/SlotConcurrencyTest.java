package com.vaxslot.slot;

import com.vaxslot.appointment.AppointmentRepository;
import com.vaxslot.appointment.AppointmentService;
import com.vaxslot.appointment.dto.BookAppointmentRequest;
import com.vaxslot.center.Center;
import com.vaxslot.center.CenterRepository;
import com.vaxslot.exception.SlotFullException;
import com.vaxslot.user.Role;
import com.vaxslot.user.User;
import com.vaxslot.user.UserRepository;
import com.vaxslot.user.UserStatus;
import com.vaxslot.vaccine.Vaccine;
import com.vaxslot.vaccine.VaccineRepository;
import com.vaxslot.vaccine.VaccineStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
public class SlotConcurrencyTest {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CenterRepository centerRepository;

    @Autowired
    private VaccineRepository vaccineRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private Long testSlotId;
    private List<User> testUsers = new ArrayList<>();

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        slotRepository.deleteAll();
        userRepository.deleteAll();
        centerRepository.deleteAll();
        vaccineRepository.deleteAll();

        // 1. Create 10 Test Users
        testUsers.clear();
        for (int i = 1; i <= 10; i++) {
            User user = User.builder()
                    .email("patient" + i + "@example.com")
                    .passwordHash("password_hash")
                    .fullName("Patient " + i)
                    .documentType("NID")
                    .documentNumber("NID-" + (1000000 + i))
                    .dob(LocalDate.of(1990, 1, 1))
                    .gender("MALE")
                    .role(Role.ROLE_PATIENT)
                    .status(UserStatus.ACTIVE)
                    .build();
            testUsers.add(userRepository.save(user));
        }

        // 2. Create Vaccine
        Vaccine vaccine = Vaccine.builder()
                .name("COVID-19 Pfizer")
                .manufacturer("Pfizer-BioNTech")
                .requiredDoses(2)
                .intervalDays(21)
                .minAge(12)
                .status(VaccineStatus.ACTIVE)
                .build();
        vaccine = vaccineRepository.save(vaccine);

        // 3. Create Center
        Center center = Center.builder()
                .name("Dhaka General Hospital")
                .address("123 Hospital Road")
                .city("Dhaka")
                .district("Dhaka")
                .maxDailyCapacity(500)
                .build();
        center = centerRepository.save(center);

        // 4. Create Single Slot with Capacity = 1
        Slot slot = Slot.builder()
                .center(center)
                .vaccine(vaccine)
                .slotDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(10, 30))
                .totalCapacity(1)  // Exactly 1 seat available!
                .bookedCount(0)
                .status(SlotStatus.AVAILABLE)
                .build();
        slot = slotRepository.save(slot);
        testSlotId = slot.getId();
    }

    @Test
    @DisplayName("Pessimistic Concurrency Test: 10 threads booking the LAST available seat simultaneously")
    void testConcurrentSlotBooking_NoDoubleBookingAllowed() throws InterruptedException {
        int numberOfThreads = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < numberOfThreads; i++) {
            final int userIndex = i;
            futures.add(executorService.submit(() -> {
                try {
                    latch.await(); // Wait for signal so all 10 threads start simultaneously
                    BookAppointmentRequest req = new BookAppointmentRequest();
                    req.setSlotId(testSlotId);

                    appointmentService.bookAppointment(testUsers.get(userIndex).getId(), req);
                    successCount.incrementAndGet();
                } catch (SlotFullException | ObjectOptimisticLockingFailureException e) {
                    failureCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                }
            }));
        }

        // Release latch to trigger all threads simultaneously
        latch.countDown();
        executorService.shutdown();
        boolean finished = executorService.awaitTermination(10, TimeUnit.SECONDS);
        assertTrue(finished, "Execution timed out");

        // Assertions
        System.out.println("=================================================");
        System.out.println("CONCURRENCY TEST RESULTS:");
        System.out.println("Successful Bookings: " + successCount.get());
        System.out.println("Failed (Rejected) Bookings: " + failureCount.get());
        System.out.println("=================================================");

        assertEquals(1, successCount.get(), "Exactly 1 user should succeed in booking the last seat!");
        assertEquals(9, failureCount.get(), "Exactly 9 users should be rejected when slot is full!");

        // Verify DB State
        Slot updatedSlot = slotRepository.findById(testSlotId).orElseThrow();
        assertEquals(1, updatedSlot.getBookedCount(), "Database bookedCount must equal 1!");
        assertEquals(SlotStatus.FULL, updatedSlot.getStatus(), "Slot status must be updated to FULL!");
        assertEquals(1, appointmentRepository.count(), "Total appointment records in DB must be exactly 1!");
    }
}
