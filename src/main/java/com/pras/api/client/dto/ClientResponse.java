package com.pras.api.client.dto;

import com.pras.api.enums.Status;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ClientResponse {

    private UUID id;

    private String name;

    private String baseUrl;

    private String apiKey;

    private Status status;

}