package com.gestobra.clients.repository;

import com.gestobra.clients.entity.Client;
import com.gestobra.clients.enums.ClientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    boolean existsByDocumentNumberIgnoreCase(String documentNumber);

    @Query("""
            SELECT c FROM Client c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:search IS NULL OR
                   LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(c.documentNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(c.contactName, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Client> search(@Param("search") String search,
                        @Param("status") ClientStatus status,
                        Pageable pageable);
}
