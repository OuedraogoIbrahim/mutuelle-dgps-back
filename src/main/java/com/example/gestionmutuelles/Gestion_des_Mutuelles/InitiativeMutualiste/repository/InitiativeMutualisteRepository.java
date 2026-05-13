package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.repository;

import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InitiativeMutualisteRepository extends JpaRepository<Mutuelle, UUID> {

        /**
         * Récupère les mutuelles dont le type est INITIATIVE_MUTUALISTE
         */
        @Query("SELECT DISTINCT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE m.type = 'INITIATIVE_MUTUALISTE' " +
                        "ORDER BY m.nom")
        Page<Mutuelle> findAllInitiativeMutualiste(Pageable pageable);

        /**
         * Récupère les initiatives mutualistes avec filtres optionnels
         */
        @Query("SELECT DISTINCT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE m.type = 'INITIATIVE_MUTUALISTE' " +
                        "AND (:code IS NULL OR LOWER(m.code) LIKE LOWER(CONCAT('%', :code, '%'))) " +
                        "AND (:nom IS NULL OR LOWER(m.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) " +
                        "AND (:categorie IS NULL OR LOWER(m.categorie) LIKE LOWER(CONCAT('%', :categorie, '%'))) " +
                        "AND (:regionId IS NULL OR m.region.id = :regionId) " +
                        "ORDER BY m.nom")
        Page<Mutuelle> findByFilters(
                        @Param("code") String code,
                        @Param("nom") String nom,
                        @Param("categorie") String categorie,
                        @Param("regionId") UUID regionId,
                        Pageable pageable);

        /**
         * Compte les initiatives mutualistes
         */
        @Query("SELECT COUNT(m) FROM Mutuelle m WHERE m.type = 'INITIATIVE_MUTUALISTE'")
        long countInitiativeMutualiste();

        /**
         * Récupère une initiative mutualiste par son ID
         */
        @Query("SELECT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE m.id = :id AND m.type = 'INITIATIVE_MUTUALISTE'")
        Optional<Mutuelle> findByIdInitiativeMutualiste(@Param("id") UUID id);

        /**
         * Récupère TOUTES les initiatives mutualistes sans pagination
         */
        @Query("SELECT DISTINCT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE m.type = 'INITIATIVE_MUTUALISTE' " +
                        "ORDER BY m.nom")
        List<Mutuelle> findAllInitiativeMutualiste();
}
