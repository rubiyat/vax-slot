package com.vaxslot.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DependentRepository extends JpaRepository<Dependent, Long> {
    List<Dependent> findByUserId(Long userId);
    Optional<Dependent> findByIdAndUserId(Long id, Long userId);
}
