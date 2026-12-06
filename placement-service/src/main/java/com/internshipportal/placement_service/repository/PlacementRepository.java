package com.internshipportal.placement_service.repository;

import com.internshipportal.placement_service.model.Placement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlacementRepository extends JpaRepository<Placement, Long> {
}