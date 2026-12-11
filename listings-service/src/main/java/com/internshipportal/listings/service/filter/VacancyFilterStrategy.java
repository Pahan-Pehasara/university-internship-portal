package com.internshipportal.listings.service.filter;

import com.internshipportal.listings.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;

public interface VacancyFilterStrategy {
    Specification<Vacancy> toSpecification();
}
