package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EquipeController.class)
class EquipeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IEquipeService equipeService;

    private Equipe sampleEquipe() {
        Entreprise ent = new Entreprise();
        ent.setId(2L);
        Equipe eq = new Equipe();
        eq.setId(1L);
        eq.setNom("Alpha");
        eq.setSpecialite("DevOps");
        eq.setEntreprise(ent);
        return eq;
    }

    @Test
    void addEquipe_returnsDto() throws Exception {
        when(equipeService.addEquipe(any())).thenReturn(sampleEquipe());

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alpha\",\"specialite\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alpha"))
                .andExpect(jsonPath("$.entrepriseId").value(2));
    }

    @Test
    void updateEquipe_returnsDto() throws Exception {
        when(equipeService.updateEquipe(any())).thenReturn(sampleEquipe());

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Alpha\",\"specialite\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialite").value("DevOps"));
    }

    @Test
    void deleteEquipe_returns200() throws Exception {
        doNothing().when(equipeService).deleteEquipe(1L);

        mockMvc.perform(delete("/equipe/delete/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getEquipeById_returnsDto() throws Exception {
        when(equipeService.getEquipeById(1L)).thenReturn(sampleEquipe());

        mockMvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getAllEquipes_returnsList() throws Exception {
        when(equipeService.getAllEquipes()).thenReturn(List.of(sampleEquipe()));

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getEquipesByEntreprise_returnsList() throws Exception {
        when(equipeService.getEquipesByEntreprise(2L)).thenReturn(List.of(sampleEquipe()));

        mockMvc.perform(get("/equipe/by-entreprise/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entrepriseId").value(2));
    }

    @Test
    void assignEquipeToEntreprise_returnsDto() throws Exception {
        when(equipeService.assignEquipeToEntreprise(1L, 2L)).thenReturn(sampleEquipe());

        mockMvc.perform(put("/equipe/assign-entreprise/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrepriseId").value(2));
    }

    @Test
    void assignEquipeToProjet_returnsDto() throws Exception {
        when(equipeService.assignEquipeToProjet(1L, 3L)).thenReturn(sampleEquipe());

        mockMvc.perform(put("/equipe/assign-projet/1/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}
