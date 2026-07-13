package com.pras.api.recovery.repository;

import com.pras.api.client.entity.Client;
import com.pras.api.enums.RecoveryStatus;
import com.pras.api.recovery.entity.RecoveryRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecoveryRepository extends JpaRepository<RecoveryRequest, UUID> {

    Optional<RecoveryRequest> findByOtp(String otp);
    Optional<RecoveryRequest> findTopByClientAndIdentifierOrderByCreatedAtDesc(

            Client client,

            String identifier);

    List<RecoveryRequest> findAllByOrderByCreatedAtDesc();

    long countByStatus(RecoveryStatus status);
    @Query("""
select r
from RecoveryRequest r
join fetch r.client
order by r.createdAt desc
""")
    List<RecoveryRequest> findAllWithClient();

    List<RecoveryRequest>
    findAllByCreatedAtAfter(
            LocalDateTime date
    );

    List<RecoveryRequest> findTop5ByOrderByCreatedAtDesc();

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