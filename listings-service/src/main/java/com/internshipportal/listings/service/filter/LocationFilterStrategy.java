package com.internshipportal.listings.service.filter;

import com.internshipportal.listings.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;

public class LocationFilterStrategy implements VacancyFilterStrategy {
    private final String location;

    public LocationFilterStrategy(String location) {
        this.location = location;
    }

    @Override
    public Specification<Vacancy> toSpecification() {
        return (root, query, cb) -> {
            if (location == null || location.isBlank()) return cb.conjunction();
            return cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%");
        };
    }
}
