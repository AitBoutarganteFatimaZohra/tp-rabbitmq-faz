package com.faz.fazetudiantconsumer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EtudiantMessage {
    private String matricule;
    private String nom;
    private String filiere;
}