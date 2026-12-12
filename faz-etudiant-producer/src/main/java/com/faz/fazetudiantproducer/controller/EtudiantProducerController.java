package com.faz.fazetudiantproducer.controller;

import com.faz.fazetudiantproducer.dto.EtudiantMessage;
import com.faz.fazetudiantproducer.service.EtudiantProducerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantProducerController {

    private static final Logger log = LoggerFactory.getLogger(EtudiantProducerController.class);
    private final EtudiantProducerService service;

    public EtudiantProducerController(EtudiantProducerService service) {
        this.service = service;
    }

    @PostMapping("/envoyer")
    public ResponseEntity<String> envoyer(@RequestBody EtudiantMessage etudiant) {
        service.publier(etudiant);
        log.info("Étudiant publié : {}", etudiant);
        return ResponseEntity.ok("Étudiant envoyé : " + etudiant);
    }
}