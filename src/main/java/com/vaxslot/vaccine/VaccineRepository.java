package com.vaxslot.vaccine;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
    Optional<Vaccine> findByName(String name);
    boolean existsByName(String name);

    @Query("SELECT v FROM Vaccine v WHERE " +
           "(:name IS NULL OR LOWER(v.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:minAge IS NULL OR v.minAge <= :minAge) AND " +
           "(:status IS NULL OR v.status = :status)")
    Page<Vaccine> searchVaccines(
            @Param("name") String name,
            @Param("minAge") Integer minAge,
            @Param("status") VaccineStatus status,
            Pageable pageable);
}
