package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneActeMedicalInterMutualite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LigneActeMedicalInterMutualiteRepository extends JpaRepository<LigneActeMedicalInterMutualite, UUID> {

    /**
     * Récupère toutes les lignes d'un acte médical inter-mutuelle
     */
    List<LigneActeMedicalInterMutualite> findByActeMedicalInterMutualiteId(UUID acteMedicalInterMutualiteId);

    /**
     * Supprime toutes les lignes d'un acte médical inter-mutuelle
     */
    void deleteByActeMedicalInterMutualiteId(UUID acteMedicalInterMutualiteId);
}
