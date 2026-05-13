package com.example.gestionmutuelles.Entity.Repository;

import com.example.gestionmutuelles.Entity.LigneBordereauInterMutualite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LigneBordereauInterMutualiteRepository extends JpaRepository<LigneBordereauInterMutualite, UUID> {

    /**
     * Récupère toutes les lignes d'un bordereau inter-mutuelle
     */
    @Query("SELECT l FROM LigneBordereauInterMutualite l WHERE l.bordereau.id = :bordereauId")
    List<LigneBordereauInterMutualite> findByBordereauId(@Param("bordereauId") UUID bordereauId);
}
