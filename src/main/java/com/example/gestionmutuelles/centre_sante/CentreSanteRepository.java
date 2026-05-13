package com.example.gestionmutuelles.centre_sante;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.TypeCentreSante;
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
public interface CentreSanteRepository extends JpaRepository<CentreSante, UUID> {

        // Recherche par code
        Optional<CentreSante> findByCodeAndDeletedAtIsNull(String code);

        // Recherche avec soft delete
        List<CentreSante> findAllByDeletedAtIsNull();

        Page<CentreSante> findAllByDeletedAtIsNull(Pageable pageable);

        // Recherche par liste d'IDs (pour les centres d'une mutuelle)
        Page<CentreSante> findByIdInAndDeletedAtIsNull(List<UUID> ids, Pageable pageable);

        // Recherche par type
        List<CentreSante> findByTypeAndDeletedAtIsNull(TypeCentreSante type);

        Page<CentreSante> findByTypeAndDeletedAtIsNull(TypeCentreSante type, Pageable pageable);

        // Recherche par statut
        List<CentreSante> findByStatutAndDeletedAtIsNull(StatutCentreSante statut);

        Page<CentreSante> findByStatutAndDeletedAtIsNull(StatutCentreSante statut, Pageable pageable);

        // Recherche par région
        List<CentreSante> findByRegionIdAndDeletedAtIsNull(UUID regionId);

        Page<CentreSante> findByRegionIdAndDeletedAtIsNull(UUID regionId, Pageable pageable);

        // Recherche par province
        List<CentreSante> findByProvinceIdAndDeletedAtIsNull(UUID provinceId);

        // Recherche par commune
        List<CentreSante> findByCommuneIdAndDeletedAtIsNull(UUID communeId);

        // Recherche par localité
        List<CentreSante> findByLocaliteIdAndDeletedAtIsNull(UUID localiteId);

        // Recherche par nom (contient)
        @Query("SELECT c FROM CentreSante c WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :nom, '%')) AND c.deletedAt IS NULL")
        List<CentreSante> searchByNom(@Param("nom") String nom);

        @Query("SELECT c FROM CentreSante c WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :nom, '%')) AND c.deletedAt IS NULL")
        Page<CentreSante> searchByNom(@Param("nom") String nom, Pageable pageable);

        // Recherche combinée
        @Query("SELECT c FROM CentreSante c WHERE " +
                        "(:type IS NULL OR c.type = :type) AND " +
                        "(:statut IS NULL OR c.statut = :statut) AND " +
                        "(:regionId IS NULL OR c.region.id = :regionId) AND " +
                        "(:nom IS NULL OR LOWER(c.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
                        "c.deletedAt IS NULL")
        Page<CentreSante> searchCentres(
                        @Param("type") TypeCentreSante type,
                        @Param("statut") StatutCentreSante statut,
                        @Param("regionId") UUID regionId,
                        @Param("nom") String nom,
                        Pageable pageable);

        // Comptage
        long countByDeletedAtIsNull();

        long countByTypeAndDeletedAtIsNull(TypeCentreSante type);

        long countByStatutAndDeletedAtIsNull(StatutCentreSante statut);

        long countByRegionIdAndDeletedAtIsNull(UUID regionId);

        /**
         * Recherche les centres de santé NON associés à une mutuelle avec filtres
         * optionnels
         * Exclut les centres déjà associés à la mutuelle via la table pivot
         * mutuelle_centre_sante
         */
        @Query("SELECT c FROM CentreSante c WHERE " +
                        "c.id NOT IN (SELECT mcs.centreSante.id FROM MutuelleCentreSante mcs WHERE mcs.mutuelle.id = :mutuelleId) AND "
                        +
                        "(:nom IS NULL OR LOWER(c.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
                        "(:code IS NULL OR LOWER(c.code) LIKE LOWER(CONCAT('%', :code, '%'))) AND " +
                        "c.deletedAt IS NULL")
        Page<CentreSante> findCentresNonAssociesAvecFiltre(
                        @Param("mutuelleId") UUID mutuelleId,
                        @Param("nom") String nom,
                        @Param("code") String code,
                        Pageable pageable);
}
