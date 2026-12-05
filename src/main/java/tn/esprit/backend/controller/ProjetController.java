package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/projet")
@AllArgsConstructor
public class ProjetController {

    IProjetService projetService;

    // ---- mapping helpers ------------------------------------------------

    private Projet toEntity(ProjetDTO dto) {
        return Projet.builder()
                .id(dto.getId())
                .sujet(dto.getSujet())
                .build();
    }

    private ProjetDTO toDto(Projet p) {
        return ProjetDTO.builder()
                .id(p.getId())
                .sujet(p.getSujet())
                .build();
    }

    // ---- endpoints -------------------------------------------------------

    @PostMapping("/add")
    public ProjetDTO addProjet(@RequestBody ProjetDTO dto) {
        return toDto(projetService.addProjet(toEntity(dto)));
    }

    @PutMapping("/update")
    public ProjetDTO updateProjet(@RequestBody ProjetDTO dto) {
        return toDto(projetService.updateProjet(toEntity(dto)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDTO getProjetById(@PathVariable Long id) {
        return toDto(projetService.getProjetById(id));
    }

    @GetMapping("/all")
    public List<ProjetDTO> getAllProjets() {
        return projetService.getAllProjets()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
