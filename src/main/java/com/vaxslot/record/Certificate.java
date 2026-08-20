package com.vaxslot.record;

import com.vaxslot.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "certificates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String certNumber;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "record_id", nullable = false)
    private VaccinationRecord record;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder.Default
    private LocalDateTime issueDate = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String digitalSignature;

    @Builder.Default
    private int downloadCount = 0;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
