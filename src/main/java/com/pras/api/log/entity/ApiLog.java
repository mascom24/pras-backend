package com.pras.api.log.entity;

import com.pras.api.client.entity.Client;
import com.pras.api.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "api_logs")
public class ApiLog extends BaseEntity {

    @Column(nullable = false, length = 15)
    private String method;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(nullable = false)
    private Integer status;

    @Column(nullable = false)
    private Long responseTime;

    @Column(length = 80)
    private String ipAddress;

    @Column(columnDefinition = "TEXT")
    private String endpoint;

    @Column(columnDefinition = "TEXT")
    private String userAgent;

    @Column(columnDefinition = "TEXT")
    private String apiKey;

}