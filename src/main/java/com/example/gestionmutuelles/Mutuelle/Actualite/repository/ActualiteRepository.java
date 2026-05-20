package com.example.gestionmutuelles.Mutuelle.Actualite.repository;

import com.example.gestionmutuelles.Entity.Actualite;
import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour les actualités
 */
@Repository
public interface ActualiteRepository extends JpaRepository<Actualite, UUID> {

        /**
         * Trouve toutes les actualités d'une mutuelle
         */
        Page<Actualite> findByMutuelleId(UUID mutuelleId, Pageable pageable);

        /**
         * Trouve les actualités d'une mutuelle par statut
         */
        Page<Actualite> findByMutuelleIdAndStatut(UUID mutuelleId, StatutActualite statut, Pageable pageable);

        /**
         * Trouve toutes les actualités par statut (toutes mutuelles)
         */
        Page<Actualite> findByStatut(StatutActualite statut, Pageable pageable);

        /**
         * Trouve toutes les actualités sauf un statut donné (pour exclure BROUILLON
         * côté admin)
         */
        Page<Actualite> findByStatutNot(StatutActualite statut, Pageable pageable);

        /**
         * Trouve toutes les actualités d'une mutuelle sauf un statut donné
         */
        Page<Actualite> findByMutuelleIdAndStatutNot(UUID mutuelleId, StatutActualite statut, Pageable pageable);

        /**
         * Trouve une actualité par ID et mutuelle
         */
        Optional<Actualite> findByIdAndMutuelleId(UUID id, UUID mutuelleId);

        /**
         * Trouve toutes les actualités admin uniquement (mutuelle_id = null)
         */
        Page<Actualite> findByMutuelleIsNull(Pageable pageable);

        /**
         * Trouve toutes les actualités publiées dont la date de validité n'est pas
         * dépassée
         * (dateValidite >= aujourd'hui ou dateValidite IS NULL)
         */
        @Query("SELECT a FROM Actualite a WHERE a.statut = :statut AND (a.dateValidite IS NULL OR a.dateValidite >= :today) ORDER BY a.createdAt DESC")
        Page<Actualite> findByStatutAndValidDate(@Param("statut") StatutActualite statut,
                        @Param("today") LocalDate today,
                        Pageable pageable);

        /**
         * Trouve les actualités publiées d'une mutuelle dont la date de validité n'est
         * pas dépassée
         */
        @Query("SELECT a FROM Actualite a WHERE a.statut = :statut AND a.mutuelle.id = :mutuelleId AND (a.dateValidite IS NULL OR a.dateValidite >= :today) ORDER BY a.createdAt DESC")
        Page<Actualite> findByMutuelleIdAndStatutAndValidDate(@Param("mutuelleId") UUID mutuelleId,
                        @Param("statut") StatutActualite statut, @Param("today") LocalDate today, Pageable pageable);

        /**
         * ============ MÉTHODES POLYMORPHIQUES ============
         * Trouve les actualités par type de soumettant (FEDERATION, UNION,
         * STRUCTURE_APPUI, etc.)
         */
        Page<Actualite> findByTypeSoumettant(TypeSoumettant typeSoumettant, Pageable pageable);

        /**
         * Trouve les actualités par ID du soumettant (ID de la Federation, Union, ou
         * StructureAppui)
         */
        Page<Actualite> findBySoumettantId(UUID soumettantId, Pageable pageable);

        /**
         * Trouve les actualités par type de soumettant ET statut (pour adminFilter par
         * exemple)
         */
        Page<Actualite> findByTypeSoumettantAndStatut(TypeSoumettant typeSoumettant, StatutActualite statut,
                        Pageable pageable);

        /**
         * Trouve les actualités par type de soumettant SAUF un statut donné
         */
        Page<Actualite> findByTypeSoumettantAndStatutNot(TypeSoumettant typeSoumettant, StatutActualite statut,
                        Pageable pageable);

        /**
         * Récupère les 5 actualités publiées les plus récentes sans considération de date de validité
         * Utilisé comme fallback quand aucune actualité n'est trouvée dans la plage de dates valides
         */
        @Query("SELECT a FROM Actualite a WHERE a.statut = :statut ORDER BY a.createdAt DESC LIMIT 5")
        java.util.List<Actualite> findTop5PublishedActualites(@Param("statut") StatutActualite statut);
}
