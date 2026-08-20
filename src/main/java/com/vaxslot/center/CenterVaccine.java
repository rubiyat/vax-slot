package com.vaxslot.center;

import com.vaxslot.vaccine.Vaccine;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "center_vaccines", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"center_id", "vaccine_id"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CenterVaccine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "center_id", nullable = false)
    private Center center;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vaccine_id", nullable = false)
    private Vaccine vaccine;

    @Builder.Default
    private int stockQuantity = 0;
}
