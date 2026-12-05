package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/entreprise")
@AllArgsConstructor
public class EntrepriseController {

    IEntrepriseService entrepriseService;

    // ---- mapping helpers ------------------------------------------------

    private Entreprise toEntity(EntrepriseDTO dto) {
        return Entreprise.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .adresse(dto.getAdresse())
                .build();
    }

    private EntrepriseDTO toDto(Entreprise e) {
        return EntrepriseDTO.builder()
                .id(e.getId())
                .nom(e.getNom())
                .adresse(e.getAdresse())
                .build();
    }

    // ---- endpoints -------------------------------------------------------

    @PostMapping("/add")
    public EntrepriseDTO addEntreprise(@RequestBody EntrepriseDTO dto) {
        return toDto(entrepriseService.addEntreprise(toEntity(dto)));
    }

    @PutMapping("/update")
    public EntrepriseDTO updateEntreprise(@RequestBody EntrepriseDTO dto) {
        return toDto(entrepriseService.updateEntreprise(toEntity(dto)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEntreprise(@PathVariable Long id) {
        entrepriseService.deleteEntreprise(id);
    }

    @GetMapping("/get/{id}")
    public EntrepriseDTO getEntrepriseById(@PathVariable Long id) {
        return toDto(entrepriseService.getEntrepriseById(id));
    }

    @GetMapping("/all")
    public List<EntrepriseDTO> getAllEntreprises() {
        return entrepriseService.getAllEntreprises()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
