package com.example.gestionmutuelles.COTEMS.Repository;

import com.example.gestionmutuelles.Entity.AssignationDossierCotems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Repository générique pour AssignationDossierCotems
 * 
 * NOTE: Avec l'héritage JOINED, nous ne pouvons pas faire de queries sur
 * 'demandeAgrement'
 * car cet attribut est redéfini dans les sous-classes avec des types
 * différents.
 * Utilisez plutôt les repositories typés: AssignationDossierMutuelleRepository,
 * AssignationDossierFederationRepository, AssignationDossierUnionRepository
 */
public interface AssignationDossierCotemsRepository extends JpaRepository<AssignationDossierCotems, UUID> {

        /**
         * Trouver toutes les assignations d'un utilisateur COTEMS (non supprimées)
         * Combine les résultats de tous les types
         */
        @Query("SELECT a FROM AssignationDossierCotems a " +
                        "LEFT JOIN FETCH a.assignePar " +
                        "WHERE a.utilisateurCotems.id = :userId " +
                        "AND a.deletedAt IS NULL " +
                        "ORDER BY a.dateAssignation DESC")
        List<AssignationDossierCotems> findByUtilisateurCotemsIdAndNotDeleted(@Param("userId") UUID userId);
}
