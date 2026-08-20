package com.vaxslot.center;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CenterVaccineRepository extends JpaRepository<CenterVaccine, Long> {
    List<CenterVaccine> findByCenterId(Long centerId);
    Optional<CenterVaccine> findByCenterIdAndVaccineId(Long centerId, Long vaccineId);
    void deleteByCenterIdAndVaccineId(Long centerId, Long vaccineId);
}
