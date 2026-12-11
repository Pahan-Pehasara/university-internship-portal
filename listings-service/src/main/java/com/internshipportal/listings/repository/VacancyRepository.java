
package com.internshipportal.listings.repository;

import com.internshipportal.listings.model.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VacancyRepository extends JpaRepository<Vacancy, Long>,
        JpaSpecificationExecutor<Vacancy> {

    List<Vacancy> findAllByOwnerIdOrderByIdDesc(Long ownerId);

    Optional<Vacancy> findByIdAndOwnerId(Long id, Long ownerId);
}
