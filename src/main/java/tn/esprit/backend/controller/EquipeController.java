package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EquipeDTO;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
public class EquipeController {

    IEquipeService equipeService;

    // ---- mapping helpers ------------------------------------------------

    private Equipe toEntity(EquipeDTO dto) {
        return Equipe.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .specialite(dto.getSpecialite())
                .build();
    }

    private EquipeDTO toDto(Equipe e) {
        return EquipeDTO.builder()
                .id(e.getId())
                .nom(e.getNom())
                .specialite(e.getSpecialite())
                .entrepriseId(e.getEntreprise() != null ? e.getEntreprise().getId() : null)
                .build();
    }

    // ---- endpoints -------------------------------------------------------

    @PostMapping("/add")
    public EquipeDTO addEquipe(@RequestBody EquipeDTO dto) {
        return toDto(equipeService.addEquipe(toEntity(dto)));
    }

    @PutMapping("/update")
    public EquipeDTO updateEquipe(@RequestBody EquipeDTO dto) {
        return toDto(equipeService.updateEquipe(toEntity(dto)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public EquipeDTO getEquipeById(@PathVariable Long id) {
        return toDto(equipeService.getEquipeById(id));
    }

    @GetMapping("/all")
    public List<EquipeDTO> getAllEquipes() {
        return equipeService.getAllEquipes()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<EquipeDTO> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public EquipeDTO assignEquipeToEntreprise(@PathVariable Long equipeId,
                                              @PathVariable Long entrepriseId) {
        return toDto(equipeService.assignEquipeToEntreprise(equipeId, entrepriseId));
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public EquipeDTO assignEquipeToProjet(@PathVariable Long equipeId,
                                          @PathVariable Long projetId) {
        return toDto(equipeService.assignEquipeToProjet(equipeId, projetId));
    }
}
