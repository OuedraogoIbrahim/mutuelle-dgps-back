package com.example.gestionmutuelles.centre_sante.ActeMedical.Repository;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneActeMedicalPayeeParBeneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LigneActeMedicalPayeeParBeneficiaireRepository
        extends JpaRepository<LigneActeMedicalPayeeParBeneficiaire, UUID> {
}
