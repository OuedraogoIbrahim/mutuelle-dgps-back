package com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository;

import com.example.gestionmutuelles.Entity.Union;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Repository
public interface UnionRepository extends JpaRepository<Union, UUID> {

        boolean existsByCode(String code);

        Optional<Union> findByCode(String code);

        Page<Union> findByStatut(Boolean statut, Pageable pageable);

        List<Union> findByFederationId(UUID federationId);

        @Query("SELECT u FROM Union u WHERE " +
                        "(:code IS NULL OR LOWER(u.code) LIKE LOWER(CONCAT('%', :code, '%'))) AND " +
                        "(:intitule IS NULL OR LOWER(u.intitule) LIKE LOWER(CONCAT('%', :intitule, '%'))) AND " +
                        "(:statut IS NULL OR u.statut = :statut)")
        Page<Union> findByFilters(
                        @Param("code") String code,
                        @Param("intitule") String intitule,
                        @Param("statut") Boolean statut,
                        Pageable pageable);

        /**
         * Compte les unions agrées (numeroImmatriculation et numeroArrete non null)
         */
        @Query("SELECT COUNT(u) FROM Union u WHERE u.numeroImmatriculation IS NOT NULL AND u.numeroArrete IS NOT NULL")
        long countByNumeroImmatriculationIsNotNullAndNumeroArreteIsNotNull();
}
