package com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository;

import com.example.gestionmutuelles.Entity.Service;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@org.springframework.stereotype.Repository
public interface ServiceRepository extends JpaRepository<Service, UUID> {

        // Vérifier l'existence d'un code (pour services standards uniquement)
        @Query("SELECT COUNT(s) > 0 FROM Service s WHERE s.code = :code AND s.estStandard = true AND s.deletedAt IS NULL")
        boolean existsStandardByCode(@Param("code") String code);

        // Vérifier l'existence d'un code pour une mutuelle
        @Query("SELECT COUNT(s) > 0 FROM Service s WHERE s.code = :code AND s.mutuelleId = :mutuelleId AND s.deletedAt IS NULL")
        boolean existsByCodeAndMutuelle(@Param("code") String code, @Param("mutuelleId") UUID mutuelleId);

        // Trouver un service actif par ID
        @Query("SELECT s FROM Service s WHERE s.id = :id AND s.deletedAt IS NULL")
        Optional<Service> findActiveById(@Param("id") UUID id);

        // Trouver par code (tous services actifs)
        @Query("SELECT s FROM Service s WHERE s.code = :code AND s.deletedAt IS NULL")
        Optional<Service> findByCode(@Param("code") String code);

        // Lister TOUS les services actifs (pour admin)
        @Query("SELECT s FROM Service s WHERE s.deletedAt IS NULL ORDER BY s.estStandard DESC, s.createdAt DESC")
        Page<Service> findAllActive(Pageable pageable);

        // Trouver un service actif par ID (avec statut ACTIVE et deleted_at IS NULL)
        @Query("SELECT s FROM Service s WHERE s.id = :id AND s.statut = :statut AND s.deletedAt IS NULL")
        Optional<Service> findActiveByIdAndStatut(@Param("id") UUID id, @Param("statut") StatutMutuelle statut);

        // Lister uniquement les services standards actifs
        @Query("SELECT s FROM Service s WHERE s.estStandard = true AND s.deletedAt IS NULL")
        Page<Service> findAllStandard(Pageable pageable);

        // Lister les services d'une mutuelle spécifique
        @Query("SELECT s FROM Service s WHERE s.mutuelleId = :mutuelleId AND s.deletedAt IS NULL")
        Page<Service> findByMutuelle(@Param("mutuelleId") UUID mutuelleId, Pageable pageable);

        // Lister les services d'une mutuelle filtrés par type de service
        @Query("SELECT s FROM Service s WHERE s.mutuelleId = :mutuelleId AND s.typeServiceId = :typeServiceId AND s.deletedAt IS NULL")
        Page<Service> findByMutuelleAndTypeService(@Param("mutuelleId") UUID mutuelleId,
                        @Param("typeServiceId") UUID typeServiceId, Pageable pageable);

        // Lister les services d'une mutuelle filtrés par statut
        @Query("SELECT s FROM Service s WHERE s.mutuelleId = :mutuelleId AND s.statut = :statut AND s.deletedAt IS NULL")
        Page<Service> findByMutuelleAndStatut(@Param("mutuelleId") UUID mutuelleId,
                        @Param("statut") StatutMutuelle statut, Pageable pageable);

        // Lister les services d'une mutuelle filtrés par type de service ET statut
        @Query("SELECT s FROM Service s WHERE s.mutuelleId = :mutuelleId AND s.typeServiceId = :typeServiceId AND s.statut = :statut AND s.deletedAt IS NULL")
        Page<Service> findByMutuelleAndTypeServiceAndStatut(@Param("mutuelleId") UUID mutuelleId,
                        @Param("typeServiceId") UUID typeServiceId, @Param("statut") StatutMutuelle statut,
                        Pageable pageable);

        // Lister services standards + services de la mutuelle (pour affichage mutuelle)
        @Query("SELECT s FROM Service s WHERE (s.estStandard = true OR s.mutuelleId = :mutuelleId) AND s.deletedAt IS NULL")
        Page<Service> findStandardsAndMutuelleServices(@Param("mutuelleId") UUID mutuelleId, Pageable pageable);

        // Lister tous les services standards actifs avec statut ACTIVE
        @Query("SELECT s FROM Service s WHERE s.estStandard = true AND s.statut = 'ACTIVE' AND s.deletedAt IS NULL")
        List<Service> findAllStandardServicesActive();

        // Lister tous les services standards actifs (sans pagination, pour
        // seeder/packs)
        @Query("SELECT s FROM Service s WHERE s.estStandard = true AND s.deletedAt IS NULL")
        List<Service> findAllStandardServices();

        // Compter le nombre de services standards pour générer le prochain code
        @Query("SELECT COUNT(s) FROM Service s WHERE s.estStandard = true")
        long countStandardServices();

        // Compter le nombre de services d'une mutuelle pour générer le prochain code
        @Query("SELECT COUNT(s) FROM Service s WHERE s.mutuelleId = :mutuelleId")
        long countMutuelleServices(@Param("mutuelleId") UUID mutuelleId);

        // Compter le nombre de services liés à un type de service
        @Query("SELECT COUNT(s) FROM Service s WHERE s.typeServiceId = :typeServiceId AND s.deletedAt IS NULL")
        long countByTypeServiceId(@Param("typeServiceId") UUID typeServiceId);
}
