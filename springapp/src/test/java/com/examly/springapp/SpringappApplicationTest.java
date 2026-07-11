package com.examly.springapp;

import com.examly.springapp.model.Certificate;
import com.examly.springapp.repository.CertificateRepository;
import com.examly.springapp.service.CertificateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SpringappApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateRepository certificateRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_testCreateCertificateReturnsToken() throws Exception {
        Map<String, String> req = new HashMap<>();
        req.put("name", "John");
        req.put("course", "Java");
        mockMvc.perform(post("/certificates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_testDownloadCertificateReturnsPdf() throws Exception {
        mockMvc.perform(get("/certificates/abc123/download"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=certificate.pdf"))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    public void SpringBoot_ProjectAnalysisAndUMLDiagram_testSaveCertificateService() {
        Certificate cert = new Certificate("Alice", "Achievement", "2025-08-10");
        when(certificateRepository.save(any(Certificate.class))).thenReturn(cert);
        CertificateService service = new CertificateService(certificateRepository);
        Certificate saved = service.saveCertificate(cert);
        Assertions.assertEquals("Alice", saved.getPlayerName());
    }

    @Test
    public void SpringBoot_ProjectAnalysisAndUMLDiagram_testGetAllCertificatesService() {
        List<Certificate> list = Arrays.asList(
                new Certificate("A", "B", "2025"),
                new Certificate("C", "D", "2025")
        );
        when(certificateRepository.findAll()).thenReturn(list);
        CertificateService service = new CertificateService(certificateRepository);
        Assertions.assertEquals(2, service.getAllCertificates().size());
    }

    @Test
    public void SpringBoot_DatabaseAndSchemaSetup_testRepositorySaveAndFind() {
        Certificate cert = new Certificate("Bob", "Test", "2025");
        when(certificateRepository.save(any(Certificate.class))).thenReturn(cert);
        Certificate saved = certificateRepository.save(cert);
        Assertions.assertEquals("Bob", saved.getPlayerName());
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_testCreateCertificateWithoutName() throws Exception {
        Map<String, String> req = new HashMap<>();
        req.put("course", "Java");
        mockMvc.perform(post("/certificates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_testCreateCertificateWithoutCourse() throws Exception {
        Map<String, String> req = new HashMap<>();
        req.put("name", "John");
        mockMvc.perform(post("/certificates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_testTokenIsUnique() throws Exception {
        Map<String, String> req = new HashMap<>();
        req.put("name", "John");
        req.put("course", "Java");

        String token1 = mockMvc.perform(post("/certificates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        String token2 = mockMvc.perform(post("/certificates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        Assertions.assertNotEquals(token1, token2);
    }

    @Test
    public void SpringBoot_DevelopCoreAPIsAndBusinessLogic_testDownloadWithInvalidTokenStillReturnsPdf() throws Exception {
        mockMvc.perform(get("/certificates/invalidtoken/download"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    public void SpringBoot_ProjectAnalysisAndUMLDiagram_testEmptyCertificateList() {
        when(certificateRepository.findAll()).thenReturn(Collections.emptyList());
        CertificateService service = new CertificateService(certificateRepository);
        Assertions.assertTrue(service.getAllCertificates().isEmpty());
    }

}
