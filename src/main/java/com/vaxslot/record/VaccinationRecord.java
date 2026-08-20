package com.vaxslot.record;

import com.vaxslot.appointment.Appointment;
import com.vaxslot.center.Center;
import com.vaxslot.user.Dependent;
import com.vaxslot.user.User;
import com.vaxslot.vaccine.Vaccine;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "vaccination_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VaccinationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dependent_id")
    private Dependent dependent;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vaccine_id", nullable = false)
    private Vaccine vaccine;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "center_id", nullable = false)
    private Center center;

    @Column(nullable = false)
    private int doseNumber;

    @Column(nullable = false)
    private int totalDoses;

    @Column(nullable = false)
    private LocalDateTime vaccinatedAt;

    private String administeredBy;
    private String batchNumber;

    @Column(nullable = false, unique = true, length = 50)
    private String certNumber;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
