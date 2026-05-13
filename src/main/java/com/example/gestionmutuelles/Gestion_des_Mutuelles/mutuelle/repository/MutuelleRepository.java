package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository;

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
public interface MutuelleRepository extends JpaRepository<Mutuelle, UUID> {

        boolean existsByCode(String code);

        Optional<Mutuelle> findByCode(String code);

        long countByRegionId(UUID regionId);

        long countByProvinceId(UUID provinceId);

        long countByCommuneId(UUID communeId);

        @Query("SELECT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE m.id = :id")
        Optional<Mutuelle> findByIdWithRelations(@Param("id") UUID id);

        Page<Mutuelle> findByUnionId(UUID unionId, Pageable pageable);

        List<Mutuelle> findByUnionId(UUID unionId);

        List<Mutuelle> findByUnionIdIn(List<UUID> unionIds);

        Page<Mutuelle> findByType(TypeMutuelle type, Pageable pageable);

        Page<Mutuelle> findByRegionId(UUID regionId, Pageable pageable);

        List<Mutuelle> findByStructureAccompagnementId(UUID structureAccompagnementId);

        @Query("SELECT m.nom FROM Mutuelle m WHERE m.id = :id")
        Optional<String> findNomById(@Param("id") UUID id);

        @Query("SELECT m.code FROM Mutuelle m WHERE m.id = :id")
        Optional<String> findCodeById(@Param("id") UUID id);

        @Query("SELECT COUNT(m) FROM Mutuelle m WHERE m.statut = 'ACTIVE'")
        long countByStatutActive();

        @Query("SELECT DISTINCT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE (:regionId IS NULL OR m.region.id = :regionId) " +
                        "AND (:unionId IS NULL OR m.union.id = :unionId) " +
                        "AND (:estAgreee IS NULL OR m.estAgreee = :estAgreee) " +
                        "AND (:structureId IS NULL OR m.structureAccompagnement.id = :structureId) " +
                        "AND (:code IS NULL OR LOWER(m.code) LIKE LOWER(CONCAT('%', :code, '%'))) " +
                        "AND (:nom IS NULL OR LOWER(m.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) " +
                        "AND (:type IS NULL OR m.type = :type) " +
                        "AND m.type != 'INITIATIVE_MUTUALISTE' " +
                        "ORDER BY m.nom")
        Page<Mutuelle> findByFilters(
                        @Param("regionId") UUID regionId,
                        @Param("unionId") UUID unionId,
                        @Param("estAgreee") Boolean estAgreee,
                        @Param("structureId") UUID structureId,
                        @Param("code") String code,
                        @Param("nom") String nom,
                        @Param("type") TypeMutuelle type,
                        Pageable pageable);

        @Query("SELECT DISTINCT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE m.type != 'INITIATIVE_MUTUALISTE' " +
                        "ORDER BY m.nom")
        Page<Mutuelle> findAllWithRelations(Pageable pageable);

        /**
         * Récupère toutes les mutuelles en excluant les INITIATIVE_MUTUALISTE
         */
        @Query("SELECT DISTINCT m FROM Mutuelle m " +
                        "LEFT JOIN FETCH m.region " +
                        "LEFT JOIN FETCH m.province " +
                        "LEFT JOIN FETCH m.commune " +
                        "LEFT JOIN FETCH m.union " +
                        "LEFT JOIN FETCH m.structureAccompagnement " +
                        "WHERE m.type != 'INITIATIVE_MUTUALISTE' " +
                        "ORDER BY m.nom")
        List<Mutuelle> findAllExcludingInitiativeMutualiste();

        /**
         * Compte le nombre de mutuelles agréées ou non
         */
        long countByEstAgreee(boolean estAgreee);

        /**
         * Compte le nombre de mutuelles ayant une union
         */
        @Query("SELECT COUNT(m) FROM Mutuelle m WHERE m.union IS NOT NULL")
        long countByUnionIdIsNotNull();

        /**
         * Compte le nombre de mutuelles par type
         */
        long countByType(TypeMutuelle type);

        /**
         * Compte le nombre de mutuelles agrées ou non par type
         */
        long countByTypeAndEstAgreee(TypeMutuelle type, boolean estAgreee);

        /**
         * Compte les mutuelles par région (pour le classement)
         */
        @Query("SELECT r.nom, COUNT(m) FROM Mutuelle m " +
                        "JOIN m.region r " +
                        "GROUP BY r.id, r.nom " +
                        "ORDER BY COUNT(m) DESC")
        List<Object[]> countMutuellesParRegion();
}
