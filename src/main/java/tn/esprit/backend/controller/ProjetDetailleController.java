package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDetailleDTO;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
public class ProjetDetailleController {

    IProjetDetailleService projetDetailleService;

    // ---- mapping helpers ------------------------------------------------

    private ProjetDetaille toEntity(ProjetDetailleDTO dto) {
        return ProjetDetaille.builder()
                .id(dto.getId())
                .description(dto.getDescription())
                .technologie(dto.getTechnologie())
                .coutProvisoire(dto.getCoutProvisoire())
                .dateDebut(dto.getDateDebut())
                .build();
    }

    private ProjetDetailleDTO toDto(ProjetDetaille pd) {
        return ProjetDetailleDTO.builder()
                .id(pd.getId())
                .description(pd.getDescription())
                .technologie(pd.getTechnologie())
                .coutProvisoire(pd.getCoutProvisoire())
                .dateDebut(pd.getDateDebut())
                .projetId(pd.getProjet() != null ? pd.getProjet().getId() : null)
                .build();
    }

    // ---- endpoints -------------------------------------------------------

    @PostMapping("/add")
    public ProjetDetailleDTO addProjetDetaille(@RequestBody ProjetDetailleDTO dto) {
        return toDto(projetDetailleService.addProjetDetaille(toEntity(dto)));
    }

    @PutMapping("/update")
    public ProjetDetailleDTO updateProjetDetaille(@RequestBody ProjetDetailleDTO dto) {
        return toDto(projetDetailleService.updateProjetDetaille(toEntity(dto)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetailleDTO getProjetDetailleById(@PathVariable Long id) {
        return toDto(projetDetailleService.getProjetDetailleById(id));
    }

    @GetMapping("/all")
    public List<ProjetDetailleDTO> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetailleDTO> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetailleDTO assignProjetDetailleToProjet(@PathVariable Long projetDetailleId,
                                                          @PathVariable Long projetId) {
        return toDto(projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId));
    }
}
