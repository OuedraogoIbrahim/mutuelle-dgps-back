package com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository;

import com.example.gestionmutuelles.Entity.Federation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface FederationRepository extends JpaRepository<Federation, UUID> {

        boolean existsByCode(String code);

        Optional<Federation> findByCode(String code);

        @Query("SELECT f FROM Federation f WHERE " +
                        "(:code IS NULL OR LOWER(f.code) LIKE LOWER(CONCAT('%', :code, '%'))) AND " +
                        "(:nom IS NULL OR LOWER(f.nom) LIKE LOWER(CONCAT('%', :nom, '%')))")
        Page<Federation> findByFilters(
                        @Param("code") String code,
                        @Param("nom") String nom,
                        Pageable pageable);

        /**
         * Compte les fédérations agrées (numeroImmatriculation et numeroArrete non
         * null)
         */
        @Query("SELECT COUNT(f) FROM Federation f WHERE f.numeroImmatriculation IS NOT NULL AND f.numeroArrete IS NOT NULL")
        long countByNumeroImmatriculationIsNotNullAndNumeroArreteIsNotNull();
}
