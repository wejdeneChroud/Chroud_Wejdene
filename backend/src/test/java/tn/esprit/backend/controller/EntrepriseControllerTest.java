package tn.esprit.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EntrepriseController.class)
class EntrepriseControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    IEntrepriseService entrepriseService;

    private Entreprise sampleEntreprise() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        e.setNom("TechCorp");
        e.setAdresse("Tunis");
        return e;
    }

    @Test
    void addEntreprise_returnsCreatedDto() throws Exception {
        when(entrepriseService.addEntreprise(any())).thenReturn(sampleEntreprise());

        mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"TechCorp\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("TechCorp"));
    }

    @Test
    void updateEntreprise_returnsUpdatedDto() throws Exception {
        when(entrepriseService.updateEntreprise(any())).thenReturn(sampleEntreprise());

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"TechCorp\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("TechCorp"));
    }

    @Test
    void deleteEntreprise_returns200() throws Exception {
        doNothing().when(entrepriseService).deleteEntreprise(1L);

        mockMvc.perform(delete("/entreprise/delete/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getEntrepriseById_returnsDto() throws Exception {
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(sampleEntreprise());

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adresse").value("Tunis"));
    }

    @Test
    void getAllEntreprises_returnsList() throws Exception {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(sampleEntreprise()));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
