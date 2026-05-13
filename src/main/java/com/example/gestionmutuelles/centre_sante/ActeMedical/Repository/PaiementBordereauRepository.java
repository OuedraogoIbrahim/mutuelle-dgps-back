package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.PaiementBordereau;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PaiementBordereauRepository extends JpaRepository<PaiementBordereau, UUID> {

    /**
     * Récupère l'historique des paiements d'un bordereau
     */
    @Query("SELECT p FROM PaiementBordereau p WHERE p.bordereau.id = :bordereauId ORDER BY p.datePaiement DESC")
    List<PaiementBordereau> findByBordereauIdOrderByDatePaiementDesc(@Param("bordereauId") UUID bordereauId);
}
