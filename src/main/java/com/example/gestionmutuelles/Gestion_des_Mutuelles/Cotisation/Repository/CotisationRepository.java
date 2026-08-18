package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository;

import com.example.gestionmutuelles.Entity.Cotisation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CotisationRepository extends JpaRepository<Cotisation, UUID> {

        @Query("SELECT c FROM Cotisation c " +
                        "LEFT JOIN FETCH c.adherent a " +
                        "LEFT JOIN FETCH a.localite " +
                        "LEFT JOIN FETCH c.personneACharge p " +
                        "LEFT JOIN FETCH p.adherent pa " +
                        "WHERE c.id = :id AND c.deletedAt IS NULL")
        Optional<Cotisation> findActiveById(@Param("id") UUID id);

        @Query("SELECT c FROM Cotisation c " +
                        "LEFT JOIN FETCH c.adherent a " +
                        "LEFT JOIN FETCH a.localite " +
                        "WHERE c.adherent.id = :adherentId " +
                        "AND c.annee = :annee " +
                        "AND c.deletedAt IS NULL")
        Optional<Cotisation> findByAdherentAndAnnee(@Param("adherentId") UUID adherentId,
                        @Param("annee") Integer annee);

        @Query("SELECT COUNT(c) > 0 FROM Cotisation c " +
                        "WHERE c.adherent.id = :adherentId " +
                        "AND c.annee = :annee " +
                        "AND c.deletedAt IS NULL")
        boolean existsByAdherentAndAnnee(@Param("adherentId") UUID adherentId, @Param("annee") Integer annee);

        @Query("SELECT c FROM Cotisation c " +
                        "LEFT JOIN FETCH c.personneACharge p " +
                        "LEFT JOIN FETCH p.adherent pa " +
                        "LEFT JOIN FETCH pa.localite " +
                        "WHERE c.personneACharge.id = :personneAChargeId " +
                        "AND c.annee = :annee " +
                        "AND c.deletedAt IS NULL")
        Optional<Cotisation> findByPersonneAChargeAndAnnee(@Param("personneAChargeId") UUID personneAChargeId,
                        @Param("annee") Integer annee);

        @Query("SELECT COUNT(c) > 0 FROM Cotisation c " +
                        "WHERE c.personneACharge.id = :personneAChargeId " +
                        "AND c.annee = :annee " +
                        "AND c.deletedAt IS NULL")
        boolean existsByPersonneAChargeAndAnnee(@Param("personneAChargeId") UUID personneAChargeId,
                        @Param("annee") Integer annee);

        @Query("SELECT c FROM Cotisation c " +
                        "LEFT JOIN FETCH c.adherent a " +
                        "LEFT JOIN FETCH a.localite al " +
                        "LEFT JOIN FETCH c.personneACharge p " +
                        "LEFT JOIN FETCH p.adherent pa " +
                        "LEFT JOIN FETCH pa.localite pal " +
                        "WHERE (a.localite.mutuelleId = :mutuelleId OR pa.localite.mutuelleId = :mutuelleId) " +
                        "AND c.deletedAt IS NULL " +
                        "AND (:annee IS NULL OR c.annee = :annee) " +
                        "AND (:adherentId IS NULL OR c.adherent.id = :adherentId) " +
                        "AND (:personneAChargeId IS NULL OR c.personneACharge.id = :personneAChargeId) " +
                        "AND (:statut IS NULL OR c.statut = :statut) " +
                        "AND (:avecParrain IS NULL OR (:avecParrain = true AND c.parrainId IS NOT NULL) OR (:avecParrain = false AND c.parrainId IS NULL)) "
                        +
                        "AND (:parrainId IS NULL OR c.parrainId = :parrainId) " +
                        "ORDER BY c.datePaiement DESC")
        Page<Cotisation> findAllActivesByMutuelleIdWithFilters(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("annee") Integer annee,
                        @Param("adherentId") UUID adherentId,
                        @Param("personneAChargeId") UUID personneAChargeId,
                        @Param("statut") String statut,
                        @Param("avecParrain") Boolean avecParrain,
                        @Param("parrainId") UUID parrainId,
                        Pageable pageable);

        /**
         * Calcule la somme des montants payés pour un mois et une année donnés
         */
        @Query("SELECT COALESCE(SUM(c.montantPaye), 0) FROM Cotisation c " +
                        "WHERE YEAR(c.datePaiement) = :annee " +
                        "AND MONTH(c.datePaiement) = :mois " +
                        "AND c.deletedAt IS NULL")
        BigDecimal sumMontantPayeByYearAndMonth(@Param("annee") int annee, @Param("mois") int mois);

        /**
         * Vérifie si une cotisation payée existe pour un adhérent pour une année donnée
         */
        @Query("SELECT COUNT(c) > 0 FROM Cotisation c " +
                        "WHERE c.adherent.id = :adherentId " +
                        "AND c.annee = :annee " +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.deletedAt IS NULL")
        boolean existsCotisationPayeeForAdherent(@Param("adherentId") UUID adherentId, @Param("annee") Integer annee);

        /**
         * Vérifie si une cotisation payée existe pour une personne à charge pour une
         * année donnée
         */
        @Query("SELECT COUNT(c) > 0 FROM Cotisation c " +
                        "WHERE c.personneACharge.id = :personneAChargeId " +
                        "AND c.annee = :annee " +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.deletedAt IS NULL")
        boolean existsCotisationPayeeForPersonneACharge(@Param("personneAChargeId") UUID personneAChargeId,
                        @Param("annee") Integer annee);

        /**
         * Récupère toutes les cotisations payées pour un adhérent
         */
        @Query("SELECT c FROM Cotisation c " +
                        "WHERE c.adherent.id = :adherentId " +
                        "AND c.statut = :statut " +
                        "AND c.deletedAt IS NULL " +
                        "ORDER BY c.datePaiement DESC")
        List<Cotisation> findByAdherentIdAndStatut(@Param("adherentId") UUID adherentId,
                        @Param("statut") String statut);

        /**
         * Récupère toutes les cotisations payées pour une personne à charge
         */
        @Query("SELECT c FROM Cotisation c " +
                        "WHERE c.personneACharge.id = :personneAChargeId " +
                        "AND c.statut = :statut " +
                        "AND c.deletedAt IS NULL " +
                        "ORDER BY c.datePaiement DESC")
        List<Cotisation> findByPersonneAChargeIdAndStatut(@Param("personneAChargeId") UUID personneAChargeId,
                        @Param("statut") String statut);

        /**
         * Compte le nombre de cotisations pour une mutuelle
         */
        @Query("SELECT COUNT(c) FROM Cotisation c " +
                        "WHERE (c.adherent.localite.mutuelleId = :mutuelleId OR c.personneACharge.adherent.localite.mutuelleId = :mutuelleId) "
                        +
                        "AND c.deletedAt IS NULL")
        long countByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

        /**
         * Compte les cotisations payées d'un adhérent et de ses personnes à charge
         * pour une année donnée
         */
        @Query("SELECT COUNT(c) FROM Cotisation c " +
                        "WHERE c.annee = :annee " +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.deletedAt IS NULL " +
                        "AND (c.adherent.id = :adherentId OR c.personneACharge.adherent.id = :adherentId)")
        long countCotisationsPayeesByAdherentAndAnnee(@Param("adherentId") UUID adherentId,
                        @Param("annee") Integer annee);

        /**
         * Somme des montants payés pour une mutuelle
         */

        @Query("SELECT COALESCE(SUM(c.montantPaye), 0) FROM Cotisation c " +
                        "WHERE (c.adherent.localite.mutuelleId = :mutuelleId OR c.personneACharge.adherent.localite.mutuelleId = :mutuelleId) "
                        +
                        "AND c.deletedAt IS NULL")
        BigDecimal sumMontantPayeByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

        /**
         * Compte les cotisations en règle pour une mutuelle à une date donnée
         * Une cotisation est en règle si elle est payée et que la date de début des
         * soins + 12 mois >= dateRef
         */
        @Query("SELECT COUNT(c) FROM Cotisation c " +
                        "WHERE (c.adherent.localite.mutuelleId = :mutuelleId OR c.personneACharge.adherent.localite.mutuelleId = :mutuelleId) "
                        +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.dateDebutSoins IS NOT NULL " +
                        "AND c.dateDebutSoins + 12 MONTH >= :dateRef " +
                        "AND c.deletedAt IS NULL")
        long countEnRegleByMutuelleId(@Param("mutuelleId") UUID mutuelleId,
                        @Param("dateRef") java.time.LocalDateTime dateRef);

        /**
         * Compte les cotisations payées entre deux dates pour une mutuelle
         * Filtre sur datePaiement (date du paiement réel)
         */
        @Query("SELECT COUNT(c) FROM Cotisation c " +
                        "WHERE (c.adherent.localite.mutuelleId = :mutuelleId OR c.personneACharge.adherent.localite.mutuelleId = :mutuelleId) "
                        +
                        "AND c.datePaiement BETWEEN :debut AND :fin " +
                        "AND c.deletedAt IS NULL")
        long countByMutuelleIdAndDateBetween(@Param("mutuelleId") UUID mutuelleId,
                        @Param("debut") java.time.LocalDateTime debut,
                        @Param("fin") java.time.LocalDateTime fin);

        /**
         * Récupère la cotisation payée pour un adhérent pour une année donnée
         */
        @Query("SELECT c FROM Cotisation c " +
                        "WHERE c.adherent.id = :adherentId " +
                        "AND c.annee = :annee " +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.deletedAt IS NULL " +
                        "ORDER BY c.datePaiement DESC " +
                        "LIMIT 1")
        Cotisation findCotisationPayeeForAdherent(@Param("adherentId") UUID adherentId, @Param("annee") Integer annee);

        /**
         * Récupère la cotisation payée pour une personne à charge pour une année donnée
         */
        @Query("SELECT c FROM Cotisation c " +
                        "WHERE c.personneACharge.id = :personneAChargeId " +
                        "AND c.annee = :annee " +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.deletedAt IS NULL " +
                        "ORDER BY c.datePaiement DESC " +
                        "LIMIT 1")
        Cotisation findCotisationPayeeForPersonneACharge(@Param("personneAChargeId") UUID personneAChargeId,
                        @Param("annee") Integer annee);

        /**
         * Somme des montants payés entre deux dates pour une mutuelle
         * Filtre sur datePaiement (date du paiement réel)
         */
        @Query("SELECT COALESCE(SUM(c.montantPaye), 0) FROM Cotisation c " +
                        "WHERE (c.adherent.localite.mutuelleId = :mutuelleId OR c.personneACharge.adherent.localite.mutuelleId = :mutuelleId) "
                        +
                        "AND c.datePaiement BETWEEN :debut AND :fin " +
                        "AND c.deletedAt IS NULL")
        BigDecimal sumMontantByMutuelleIdAndDateBetween(@Param("mutuelleId") UUID mutuelleId,
                        @Param("debut") java.time.LocalDateTime debut,
                        @Param("fin") java.time.LocalDateTime fin);

        /**
         * Compte les adhérents DISTINCTS d'une mutuelle ayant payé leur cotisation avec
         * couverture active
         */
        @Query("SELECT COUNT(DISTINCT c.adherent.id) " +
                        "FROM Cotisation c " +
                        "WHERE c.adherent IS NOT NULL " +
                        "AND c.adherent.localite.mutuelleId = :mutuelleId " +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.dateDebutSoins IS NOT NULL " +
                        "AND c.dateDebutSoins <= :dateRef " +
                        "AND c.deletedAt IS NULL")
        Long countAdherentsWithValidCotisation(@Param("mutuelleId") UUID mutuelleId,
                        @Param("dateRef") java.time.LocalDateTime dateRef);

        /**
         * Compte les personnes à charge DISTINCTES d'une mutuelle ayant payé leur
         * cotisation avec couverture active
         */
        @Query("SELECT COUNT(DISTINCT c.personneACharge.id) " +
                        "FROM Cotisation c " +
                        "WHERE c.personneACharge IS NOT NULL " +
                        "AND c.personneACharge.adherent.localite.mutuelleId = :mutuelleId " +
                        "AND c.statut = 'PAYEE' " +
                        "AND c.dateDebutSoins IS NOT NULL " +
                        "AND c.dateDebutSoins <= :dateRef " +
                        "AND c.deletedAt IS NULL")
        Long countPersonnesAChargeWithValidCotisation(@Param("mutuelleId") UUID mutuelleId,
                        @Param("dateRef") java.time.LocalDateTime dateRef);

        /**
         * Vérifie si un adhérent est à jour de sa cotisation
         * basée sur la date de début de soins + 12 mois
         */
        @Query("SELECT COUNT(c) > 0 FROM Cotisation c " +
                        "WHERE c.adherent.id = :adherentId " +
                        "AND (c.statut = 'PAYEE' OR c.statut = 'EXONEREE') " +
                        "AND c.dateDebutSoins IS NOT NULL " +
                        "AND c.dateDebutSoins + 12 MONTH >= CURRENT_TIMESTAMP " +
                        "AND c.deletedAt IS NULL")
        boolean isAdherentAJourCotisation(@Param("adherentId") UUID adherentId);

        /**
         * Vérifie si une personne à charge est à jour de sa cotisation
         * basée sur la date de début de soins + 12 mois
         */
        @Query("SELECT COUNT(c) > 0 FROM Cotisation c " +
                        "WHERE c.personneACharge.id = :personneAChargeId " +
                        "AND (c.statut = 'PAYEE' OR c.statut = 'EXONEREE') " +
                        "AND c.dateDebutSoins IS NOT NULL " +
                        "AND c.dateDebutSoins + 12 MONTH >= CURRENT_TIMESTAMP " +
                        "AND c.deletedAt IS NULL")
        boolean isPersonneAChargeAJourCotisation(@Param("personneAChargeId") UUID personneAChargeId);

        /**
         * Récupère toutes les cotisations d'un adhérent (tous les statuts)
         * Triées par date de paiement (plus récente d'abord)
         */
        @Query("SELECT c FROM Cotisation c " +
                        "WHERE c.adherent.id = :adherentId " +
                        "AND c.deletedAt IS NULL " +
                        "ORDER BY c.datePaiement DESC NULLS LAST, c.createdAt DESC")
        List<Cotisation> findByAdherentId(@Param("adherentId") UUID adherentId);

        /**
         * Récupère toutes les cotisations d'une personne à charge (tous les statuts)
         * Triées par date de paiement (plus récente d'abord)
         */
        @Query("SELECT c FROM Cotisation c " +
                        "WHERE c.personneACharge.id = :personneAChargeId " +
                        "AND c.deletedAt IS NULL " +
                        "ORDER BY c.datePaiement DESC NULLS LAST, c.createdAt DESC")
        List<Cotisation> findByPersonneAChargeId(@Param("personneAChargeId") UUID personneAChargeId);
}
