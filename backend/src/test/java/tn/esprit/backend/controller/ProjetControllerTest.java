package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjetController.class)
class ProjetControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IProjetService projetService;

    private Projet sampleProjet() {
        Projet p = new Projet();
        p.setId(1L);
        p.setSujet("DevOps Pipeline");
        return p;
    }

    @Test
    void addProjet_returnsDto() throws Exception {
        when(projetService.addProjet(any())).thenReturn(sampleProjet());

        mockMvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"DevOps Pipeline\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("DevOps Pipeline"));
    }

    @Test
    void updateProjet_returnsDto() throws Exception {
        when(projetService.updateProjet(any())).thenReturn(sampleProjet());

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"sujet\":\"DevOps Pipeline\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteProjet_returns200() throws Exception {
        doNothing().when(projetService).deleteProjet(1L);

        mockMvc.perform(delete("/projet/delete/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getProjetById_returnsDto() throws Exception {
        when(projetService.getProjetById(1L)).thenReturn(sampleProjet());

        mockMvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("DevOps Pipeline"));
    }

    @Test
    void getAllProjets_returnsList() throws Exception {
        when(projetService.getAllProjets()).thenReturn(List.of(sampleProjet()));

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
