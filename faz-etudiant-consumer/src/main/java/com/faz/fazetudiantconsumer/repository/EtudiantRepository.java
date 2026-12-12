package com.faz.fazetudiantconsumer.repository;

import com.faz.fazetudiantconsumer.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}