package com.internshipportal.listings.service.filter;

import com.internshipportal.listings.model.Vacancy;
import com.internshipportal.listings.model.WorkMode;
import org.springframework.data.jpa.domain.Specification;

public class WorkModeFilterStrategy implements VacancyFilterStrategy {
    private final WorkMode workMode;

    public WorkModeFilterStrategy(WorkMode workMode) {
        this.workMode = workMode;
    }

    @Override
    public Specification<Vacancy> toSpecification() {
        return (root, query, cb) -> {
            if (workMode == null) return cb.conjunction();
            return cb.equal(root.get("workMode"), workMode);
        };
    }
}
