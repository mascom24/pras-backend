package com.pras.api.client.controller;

import com.pras.api.client.dto.ClientRequest;
import com.pras.api.client.dto.ClientResponse;
import com.pras.api.client.entity.Client;
import com.pras.api.client.repository.ClientRepository;
import com.pras.api.common.exception.BadRequestException;
import com.pras.api.common.exception.ResourceNotFoundException;
import com.pras.api.common.util.ApiKeyGenerator;
import com.pras.api.common.util.ResponseUtil;
import com.pras.api.enums.Status;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientRepository clientRepository;

    private final ApiKeyGenerator apiKeyGenerator;

    @PostMapping
    public Object create(
            @Valid @RequestBody ClientRequest request
    ) {

        if (clientRepository.existsByName(request.getName())) {
            throw new BadRequestException("Client name already exists.");
        }

        if (clientRepository.existsByBaseUrl(request.getBaseUrl())) {
            throw new BadRequestException("Base URL already exists.");
        }

        String apiKey;

        do {
            apiKey = apiKeyGenerator.generate();
        } while (clientRepository.findByApiKey(apiKey).isPresent());

        Client client = Client.builder()
                .name(request.getName())
                .baseUrl(request.getBaseUrl())
                .apiKey(apiKey)
                .status(Status.ACTIVE)
                .build();

        clientRepository.save(client);

        return ResponseUtil.created(
                "Client registered successfully.",
                toResponse(client)
        );
    }

    @GetMapping
    public Object getAll() {

        List<ClientResponse> response = clientRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseUtil.ok(
                "Clients retrieved successfully.",
                response
        );
    }

    @GetMapping("/{id}")
    public Object getById(
            @PathVariable UUID id
    ) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Client not found."));

        return ResponseUtil.ok(
                "Client retrieved successfully.",
                toResponse(client)
        );
    }

    @PutMapping("/{id}")
    public Object update(
            @PathVariable UUID id,
            @Valid @RequestBody ClientRequest request
    ) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Client not found."));

        clientRepository.findByName(request.getName())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Client name already exists.");
                    }
                });

        clientRepository.findByBaseUrl(request.getBaseUrl())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Base URL already exists.");
                    }
                });

        client.setName(request.getName());
        client.setBaseUrl(request.getBaseUrl());

        clientRepository.save(client);

        return ResponseUtil.ok(
                "Client updated successfully.",
                toResponse(client)
        );
    }

    @PatchMapping("/{id}/status")
    public Object changeStatus(
            @PathVariable UUID id
    ) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Client not found."));

        client.setStatus(
                client.getStatus() == Status.ACTIVE
                        ? Status.INACTIVE
                        : Status.ACTIVE
        );

        clientRepository.save(client);

        return ResponseUtil.ok(
                "Client status updated successfully.",
                toResponse(client)
        );
    }

    @DeleteMapping("/{id}")
    public Object delete(

            @PathVariable UUID id

    ) {

        Client client = clientRepository.findById(id)

                .orElseThrow(() ->

                        new ResourceNotFoundException(

                                "Client not found."

                        )

                );

        clientRepository.delete(client);

        return ResponseUtil.ok(

                "Client deleted successfully."

        );

    }

    private ClientResponse toResponse(Client client) {

        return ClientResponse.builder()
                .id(client.getId())
                .name(client.getName())
                .baseUrl(client.getBaseUrl())
                .apiKey(client.getApiKey())
                .status(client.getStatus())
                .build();
    }

}