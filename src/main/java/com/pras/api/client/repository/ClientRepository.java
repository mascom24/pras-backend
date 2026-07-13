package com.pras.api.client.repository;

import com.pras.api.client.entity.Client;
import com.pras.api.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findByApiKey(String apiKey);

    Optional<Client> findByName(String name);

    Optional<Client> findByBaseUrl(String baseUrl);

    boolean existsByName(String name);

    boolean existsByBaseUrl(String baseUrl);

    long countByStatus(Status status);

    @Query("""

SELECT

r.client.name,

COUNT(r)

FROM RecoveryRequest r

GROUP BY r.client.name

ORDER BY COUNT(r) DESC

""")
    List<Object[]> getTopClients();

}