package com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Repository;

import com.example.gestionmutuelles.Entity.Document;
import com.example.gestionmutuelles.Enum.StatutDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByStatut(StatutDocument statut);

    Page<Document> findByStatut(StatutDocument statut, Pageable pageable);

    List<Document> findByCreePar(UUID userId);

    List<Document> findByTitreContainingIgnoreCase(String titre);

    /**
     * Compte les documents par statut (pour le dashboard)
     */
    long countByStatut(StatutDocument statut);
}
