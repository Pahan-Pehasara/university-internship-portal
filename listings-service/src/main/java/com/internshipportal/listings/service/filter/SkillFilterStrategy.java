package com.internshipportal.listings.service.filter;

import com.internshipportal.listings.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;

public class SkillFilterStrategy implements VacancyFilterStrategy {
    private final String skill;

    public SkillFilterStrategy(String skill) {
        this.skill = skill;
    }

    @Override
    public Specification<Vacancy> toSpecification() {
        return (root, query, cb) -> {
            if (skill == null || skill.isBlank()) return cb.conjunction();
            return cb.like(cb.lower(root.get("requiredSkills")), "%" + skill.trim().toLowerCase() + "%");
        };
    }
}
