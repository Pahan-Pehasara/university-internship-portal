package com.internshipportal.placementservice.placement.repository;

import com.internshipportal.placementservice.placement.model.Placement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlacementRepository extends JpaRepository<Placement, Long> {
}
