package com.hotel.service;

import com.hotel.exception.ClientNotFoundException;
import com.hotel.model.Client;
import com.hotel.model.Facture;
import com.hotel.repository.ClientRepository;
import org.springframework.stereotype.Service;

@Service
public class FacturationService {

    private final ClientRepository clientRepository;
    private final NotificationService notificationService;

    public FacturationService(ClientRepository clientRepository,
                              NotificationService notificationService) {
        this.clientRepository = clientRepository;
        this.notificationService = notificationService;
    }

    /**
     * Génère une facture pour un client existant et envoie une notification email.
     */
    public Facture genererFacture(Long clientId, double montant) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Client introuvable : " + clientId));

        Facture facture = new Facture(client, montant);
        notificationService.envoyerEmail(client.getEmail(), "Votre facture : " + montant + "€");
        return facture;
    }
}
