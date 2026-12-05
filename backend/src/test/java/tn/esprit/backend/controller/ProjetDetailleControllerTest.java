package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjetDetailleController.class)
class ProjetDetailleControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IProjetDetailleService projetDetailleService;

    private ProjetDetaille sampleDetaille() {
        Projet projet = new Projet();
        projet.setId(5L);
        ProjetDetaille pd = new ProjetDetaille();
        pd.setId(1L);
        pd.setDescription("Detailed spec");
        pd.setTechnologie("Spring Boot");
        pd.setCoutProvisoire(1500.0);
        pd.setDateDebut(LocalDate.of(2026, 1, 1));
        pd.setProjet(projet);
        return pd;
    }

    @Test
    void addProjetDetaille_returnsDto() throws Exception {
        when(projetDetailleService.addProjetDetaille(any())).thenReturn(sampleDetaille());

        mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Detailed spec\",\"technologie\":\"Spring Boot\",\"coutProvisoire\":1500.0,\"dateDebut\":\"2026-01-01\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Spring Boot"))
                .andExpect(jsonPath("$.projetId").value(5));
    }

    @Test
    void updateProjetDetaille_returnsDto() throws Exception {
        when(projetDetailleService.updateProjetDetaille(any())).thenReturn(sampleDetaille());

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"description\":\"Detailed spec\",\"technologie\":\"Spring Boot\",\"coutProvisoire\":1500.0,\"dateDebut\":\"2026-01-01\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coutProvisoire").value(1500.0));
    }

    @Test
    void deleteProjetDetaille_returns200() throws Exception {
        doNothing().when(projetDetailleService).deleteProjetDetaille(1L);

        mockMvc.perform(delete("/projet-detaille/delete/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getProjetDetailleById_returnsDto() throws Exception {
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(sampleDetaille());

        mockMvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Detailed spec"));
    }

    @Test
    void getAllProjetsDetailles_returnsList() throws Exception {
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(sampleDetaille()));

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getProjetDetaillesByProjet_returnsList() throws Exception {
        when(projetDetailleService.getProjetDetaillesByProjet(5L)).thenReturn(List.of(sampleDetaille()));

        mockMvc.perform(get("/projet-detaille/by-projet/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projetId").value(5));
    }

    @Test
    void assignProjetDetailleToProjet_returnsDto() throws Exception {
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 5L)).thenReturn(sampleDetaille());

        mockMvc.perform(put("/projet-detaille/assign-projet/1/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projetId").value(5));
    }
}
