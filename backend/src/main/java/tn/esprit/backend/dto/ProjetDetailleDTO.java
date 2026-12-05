package tn.esprit.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetDetailleDTO {

    private Long id;
    private String description;
    private String technologie;
    private Double coutProvisoire;
    private LocalDate dateDebut;
    private Long projetId;
}
