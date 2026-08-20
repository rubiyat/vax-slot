package com.vaxslot.center;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CenterRepository extends JpaRepository<Center, Long> {

    @Query("SELECT c FROM Center c WHERE " +
           "(:city IS NULL OR LOWER(c.city) = LOWER(:city)) AND " +
           "(:district IS NULL OR LOWER(c.district) = LOWER(:district)) AND " +
           "(:status IS NULL OR c.status = :status)")
    Page<Center> searchCenters(
            @Param("city") String city,
            @Param("district") String district,
            @Param("status") CenterStatus status,
            Pageable pageable);
}
