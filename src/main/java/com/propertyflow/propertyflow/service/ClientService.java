package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.ClientRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Client> findVisible(User actor) {
        if (isAdmin(actor)) {
            return clientRepository.findAllByOrderByCreatedAtDesc();
        }
        return clientRepository.findByAgentOrderByCreatedAtDesc(actor);
    }

    @Transactional(readOnly = true)
    public Client findById(Long id, User actor) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found."));
        assertAccess(client, actor);
        return client;
    }

    @Transactional
    public Client create(Client client, User actor) {
        client.setAgent(actor);
        client.validate();
        return clientRepository.save(client);
    }

    @Transactional
    public Client update(Long id, Client data, User actor) {
        Client client = findById(id, actor);
        client.setFullName(data.getFullName());
        client.setPhone(data.getPhone());
        client.setEmail(data.getEmail());
        client.setBudget(data.getBudget());
        client.setPreferredType(data.getPreferredType());
        client.setPreferredCity(data.getPreferredCity());
        client.setMinAreaSqft(data.getMinAreaSqft());
        client.setPreferredLatitude(data.getPreferredLatitude());
        client.setPreferredLongitude(data.getPreferredLongitude());
        client.setRadiusKm(data.getRadiusKm());
        client.setNotes(data.getNotes());
        client.validate();
        return clientRepository.save(client);
    }

    public void assertAccess(Client client, User actor) {
        if (isAdmin(actor)) {
            return;
        }
        Long ownerId = client.getAgent().getId();
        if (ownerId == null || !ownerId.equals(actor.getId())) {
            throw new AccessDeniedException("You can only access your own clients.");
        }
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }
}