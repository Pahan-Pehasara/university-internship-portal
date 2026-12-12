package com.internshipportal.identity;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.HttpSession;

@SpringBootTest(properties = {
        "spring.profiles.active=local-auth",
        "portal.demo.password=fictional-test-password",
        "spring.datasource.url=jdbc:h2:mem:student-profile-and-cv",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class StudentProfileAndCvTests {
    @Autowired MockMvc mvc;
    @TempDir static Path cvStorage;

    @DynamicPropertySource
    static void configureCvStorage(DynamicPropertyRegistry registry) {
        registry.add("portal.cv.storage-dir", () -> cvStorage.toString());
    }

    private HttpSession login(String email) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"fictional-test-password\"}"))
                .andExpect(status().isOk()).andReturn();
        return result.getRequest().getSession(false);
    }

    @Test
    void coordinatorLogoutInvalidatesSession() throws Exception {
        MockHttpSession session = (MockHttpSession) login("coordinator@example.com");
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isNoContent());
        assertTrue(session.isInvalid());

        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onlyCoordinatorCanReadStudentCohort() throws Exception {
        String path = "/api/internal/students";
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).session((org.springframework.mock.web.MockHttpSession) login("student@example.com")))
                .andExpect(status().isForbidden());
        mvc.perform(get(path).session((org.springframework.mock.web.MockHttpSession) login("recruiter@example.com")))
                .andExpect(status().isForbidden());
        mvc.perform(get(path).session((org.springframework.mock.web.MockHttpSession) login("coordinator@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].fullName").isNotEmpty())
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void studentCanCreateAndReadOwnProfile() throws Exception {
        HttpSession session = login("student@example.com");
        String json = "{\"programme\":\"BSc Software Engineering\",\"skills\":[\"Java\",\"Spring Boot\"],\"phone\":\"+94771234567\",\"contactEmail\":\"student@example.com\"}";
        mvc.perform(put("/api/students/me/profile").session((org.springframework.mock.web.MockHttpSession) session)
                .contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.programme").value("BSc Software Engineering"));
        mvc.perform(get("/api/students/me/profile").session((org.springframework.mock.web.MockHttpSession) session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.skills[0]").value("Java"));
    }

    @Test
    void invalidProfileReturnsFieldErrors() throws Exception {
        HttpSession session = login("student@example.com");
        mvc.perform(put("/api/students/me/profile").session((org.springframework.mock.web.MockHttpSession) session)
                .contentType(APPLICATION_JSON).content("{\"programme\":\"\",\"skills\":[],\"phone\":\"abc\",\"contactEmail\":\"bad-email\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.programme").exists())
                .andExpect(jsonPath("$.fieldErrors.phone").exists());
    }

    @Test
    void studentCanUploadDownloadGrantAndRevokeCvAccess() throws Exception {
        HttpSession student = login("student@example.com");
        MockMultipartFile pdf = new MockMultipartFile("file", "fictional-cv.pdf", "application/pdf",
                "%PDF-1.4\nFictional CV for testing only\n%%EOF".getBytes());
        mvc.perform(multipart("/api/students/me/cv").file(pdf).session((org.springframework.mock.web.MockHttpSession) student))
                .andExpect(status().isOk()).andExpect(jsonPath("$.fileName").value("fictional-cv.pdf"));
        mvc.perform(get("/api/students/me/cv").session((org.springframework.mock.web.MockHttpSession) student))
                .andExpect(status().isOk()).andExpect(content().contentType("application/pdf"));
        HttpSession recruiter = login("recruiter@example.com");
        mvc.perform(get("/api/students/1/cv").session((org.springframework.mock.web.MockHttpSession) recruiter))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/students/me/cv/authorisations/2")
                        .session((org.springframework.mock.web.MockHttpSession) student))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/students/1/cv").session((org.springframework.mock.web.MockHttpSession) recruiter))
                .andExpect(status().isOk()).andExpect(content().bytes(pdf.getBytes()));
        mvc.perform(delete("/api/students/me/cv/authorisations/2")
                        .session((org.springframework.mock.web.MockHttpSession) student))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/students/1/cv").session((org.springframework.mock.web.MockHttpSession) recruiter))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsNonPdfUpload() throws Exception {
        HttpSession student = login("student@example.com");
        MockMultipartFile text = new MockMultipartFile("file", "not-a-cv.txt", "text/plain", "not a PDF".getBytes());
        mvc.perform(multipart("/api/students/me/cv").file(text).session((org.springframework.mock.web.MockHttpSession) student))
                .andExpect(status().isUnsupportedMediaType());
    }
}
