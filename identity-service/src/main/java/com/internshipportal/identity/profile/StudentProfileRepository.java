
package com.internshipportal.identity.profile;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    @Override
    @EntityGraph(attributePaths = "skills")
    Optional<StudentProfile> findById(Long studentId);
}
