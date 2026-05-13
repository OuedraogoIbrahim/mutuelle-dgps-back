package com.example.gestionmutuelles.ORGANISATIONS.Actualite.repository;

import com.example.gestionmutuelles.Entity.Actualite;
import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrganisationsActualiteRepository extends JpaRepository<Actualite, UUID> {
    Page<Actualite> findBySoumettantId(UUID soumettantId, Pageable pageable);

    Page<Actualite> findByTypeSoumettantAndSoumettantId(
            TypeSoumettant typeSoumettant, UUID soumettantId, Pageable pageable);

    Page<Actualite> findByTypeSoumettantAndSoumettantIdAndStatut(
            TypeSoumettant typeSoumettant, UUID soumettantId, StatutActualite statut, Pageable pageable);
}
