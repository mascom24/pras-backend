package com.pras.api.client.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyUserResponse {

    private boolean success;

    private String userId;

    private String email;

}