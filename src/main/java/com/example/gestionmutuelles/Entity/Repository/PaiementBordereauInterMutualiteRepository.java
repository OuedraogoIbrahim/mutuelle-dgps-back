package com.example.gestionmutuelles.Entity.Repository;

import com.example.gestionmutuelles.Entity.PaiementBordereauInterMutualite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PaiementBordereauInterMutualiteRepository
        extends JpaRepository<PaiementBordereauInterMutualite, UUID> {

    /**
     * Récupère tous les paiements d'un bordereau inter-mutuelle
     */
    @Query("SELECT p FROM PaiementBordereauInterMutualite p WHERE p.bordereau.id = :bordereauId ORDER BY p.datePaiement DESC")
    List<PaiementBordereauInterMutualite> findByBordereauId(@Param("bordereauId") UUID bordereauId);
}
