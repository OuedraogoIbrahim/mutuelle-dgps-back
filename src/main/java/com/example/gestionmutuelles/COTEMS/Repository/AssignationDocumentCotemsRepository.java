package com.example.gestionmutuelles.COTEMS.Repository;

import com.example.gestionmutuelles.Entity.AssignationDocumentCotems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AssignationDocumentCotemsRepository extends JpaRepository<AssignationDocumentCotems, UUID> {

    /**
     * Trouver tous les documents autorisés pour une assignation
     */
    @Query("SELECT ad FROM AssignationDocumentCotems ad " +
            "LEFT JOIN FETCH ad.documentAgrement " +
            "WHERE ad.assignationDossier.id = :assignationId")
    List<AssignationDocumentCotems> findByAssignationDossierId(@Param("assignationId") UUID assignationId);

    /**
     * Supprimer tous les documents autorisés d'une assignation
     */
    void deleteByAssignationDossierId(UUID assignationId);

    /**
     * Vérifier si un document est autorisé pour une assignation
     */
    @Query("SELECT CASE WHEN COUNT(ad) > 0 THEN true ELSE false END " +
            "FROM AssignationDocumentCotems ad " +
            "WHERE ad.assignationDossier.id = :assignationId " +
            "AND ad.documentAgrement.id = :documentId")
    boolean existsByAssignationDossierIdAndDocumentAgrementId(
            @Param("assignationId") UUID assignationId,
            @Param("documentId") UUID documentId);
}
