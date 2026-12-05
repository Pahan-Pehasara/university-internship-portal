package com.internshipportal.listings.config;

import com.internshipportal.listings.model.Vacancy;
import com.internshipportal.listings.model.VacancyStatus;
import com.internshipportal.listings.model.WorkMode;
import com.internshipportal.listings.repository.VacancyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class VacancyDataSeeder {

    @Bean
    CommandLineRunner seedSampleVacancies(VacancyRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Vacancy openVacancy = new Vacancy();
                openVacancy.setOwnerId(101L);
                openVacancy.setTitle("Software Engineering Intern");
                openVacancy.setDescription("Build Spring Boot microservices and REST APIs.");
                openVacancy.setRequiredSkills("Java, Spring Boot, MySQL");
                openVacancy.setLocation("Colombo");
                openVacancy.setWorkMode(WorkMode.HYBRID);
                openVacancy.setStatus(VacancyStatus.PUBLISHED);
                openVacancy.setApplicationDeadline(LocalDate.now().plusDays(14));

                Vacancy closedVacancy = new Vacancy();
                closedVacancy.setOwnerId(101L);
                closedVacancy.setTitle("Frontend React Intern");
                closedVacancy.setDescription("Develop student and recruiter portals.");
                closedVacancy.setRequiredSkills("React, TypeScript, CSS");
                closedVacancy.setLocation("Kandy");
                closedVacancy.setWorkMode(WorkMode.REMOTE);
                closedVacancy.setStatus(VacancyStatus.CLOSED);
                closedVacancy.setApplicationDeadline(LocalDate.now().plusDays(10));

                Vacancy expiredVacancy = new Vacancy();
                expiredVacancy.setOwnerId(102L);
                expiredVacancy.setTitle("Cyber Security Analyst Intern");
                expiredVacancy.setDescription("Assist with vulnerability scanning and SOC monitoring.");
                expiredVacancy.setRequiredSkills("Linux, Network Security, Python");
                expiredVacancy.setLocation("Colombo");
                expiredVacancy.setWorkMode(WorkMode.ONSITE);
                expiredVacancy.setStatus(VacancyStatus.PUBLISHED);
                expiredVacancy.setApplicationDeadline(LocalDate.now().minusDays(2));

                repository.saveAll(List.of(openVacancy, closedVacancy, expiredVacancy));
            }
        };
    }
}