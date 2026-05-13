package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository;

import com.example.gestionmutuelles.Entity.DocumentAgrement;
import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DocumentAgrementRepository extends JpaRepository<DocumentAgrement, UUID> {

    /**
     * Liste tous les documents d'une demande d'agrément
     */
    List<DocumentAgrement> findByDemandeAgrementIdOrderByDateUploadAsc(UUID demandeAgrementId);

    /**
     * Trouve un document spécifique par type dans une demande
     */
    Optional<DocumentAgrement> findByDemandeAgrementIdAndTypeDocument(UUID demandeAgrementId,
            TypeDocumentAgrement typeDocument);

    /**
     * Vérifie si tous les documents requis sont présents pour une demande
     */
    @Query("SELECT COUNT(DISTINCT d.typeDocument) FROM DocumentAgrement d WHERE d.demandeAgrement.id = :demandeId")
    long countDocumentsTypes(@Param("demandeId") UUID demandeId);

    /**
     * Compte les documents validés pour une demande
     */
    @Query("SELECT COUNT(d) FROM DocumentAgrement d WHERE d.demandeAgrement.id = :demandeId AND d.estValide = true")
    long countDocumentsValides(@Param("demandeId") UUID demandeId);

    /**
     * Supprime tous les documents d'une demande
     */
    void deleteByDemandeAgrementId(UUID demandeAgrementId);
}
