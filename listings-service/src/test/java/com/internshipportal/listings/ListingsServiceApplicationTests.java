package com.internshipportal.listings;

import com.internshipportal.listings.service.IdentityApprovalClient;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "PORTAL_LISTINGS_API_KEY=")
@AutoConfigureMockMvc
class ListingsServiceApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private IdentityApprovalClient identityApprovalClient;

    @Test
    void searchAndEligibilityWorkWithoutAServiceKey() throws Exception {
        String searchResult = mvc.perform(get("/api/vacancies/search")
                        .param("skill", "Java")
                        .param("location", "Colombo")
                        .param("workMode", "HYBRID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Software Engineering Intern"))
                .andReturn().getResponse().getContentAsString();

        Number vacancyId = JsonPath.read(searchResult, "$[0].id");
        mvc.perform(get("/api/vacancies/{id}/eligibility", vacancyId.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true));
    }

    @Test
    void recruiterApprovalCannotBeVerifiedWithoutAServiceKey() {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> identityApprovalClient.isRecruiterApproved(2L))
                .extracting(ResponseStatusException::getStatusCode)
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }
}
