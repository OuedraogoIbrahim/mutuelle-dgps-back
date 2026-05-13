package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneActeMedical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LigneActeMedicalRepository extends JpaRepository<LigneActeMedical, UUID> {

    /**
     * Trouve toutes les lignes d'un acte médical
     */
    List<LigneActeMedical> findByActeMedicalId(UUID acteMedicalId);

    /**
     * Supprime toutes les lignes d'un acte médical
     */
    void deleteByActeMedicalId(UUID acteMedicalId);
}
