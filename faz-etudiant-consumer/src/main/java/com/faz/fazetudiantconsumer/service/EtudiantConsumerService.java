package com.faz.fazetudiantconsumer.service;

import com.faz.fazetudiantconsumer.dto.EtudiantMessage;
import com.faz.fazetudiantconsumer.entity.Etudiant;
import com.faz.fazetudiantconsumer.repository.EtudiantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EtudiantConsumerService {

    private static final Logger log = LoggerFactory.getLogger(EtudiantConsumerService.class);
    private final EtudiantRepository repository;

    public EtudiantConsumerService(EtudiantRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = "${faz.rabbit.queue}")
    public void recevoir(EtudiantMessage message) {
        log.info("Message reçu : {}", message);
        Etudiant etudiant = new Etudiant(null, message.getMatricule(),
                message.getNom(), message.getFiliere());
        Etudiant sauvegarde = repository.save(etudiant);
        log.info("Étudiant enregistré en base : {}", sauvegarde);
    }
}