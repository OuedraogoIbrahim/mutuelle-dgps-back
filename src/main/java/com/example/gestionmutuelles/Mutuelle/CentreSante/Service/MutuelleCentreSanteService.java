package com.example.gestionmutuelles.Mutuelle.CentreSante.Service;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.MutuelleCentreSante;
import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Mutuelle.CentreSante.Repository.MutuelleCentreSanteRepository;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.AssocierCentresSanteRequest;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.AssocierCentresSanteResponse;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.MutuelleCentreSanteRequest;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.MutuelleCentreSanteResponse;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MutuelleCentreSanteService {

    private final CentreSanteRepository centreSanteRepository;
    private final MutuelleCentreSanteRepository mutuelleCentreSanteRepository;
    private final MutuelleRepository mutuelleRepository;
    private final RegionRepository regionRepository;

    public MutuelleCentreSanteService(
            CentreSanteRepository centreSanteRepository,
            MutuelleCentreSanteRepository mutuelleCentreSanteRepository,
            MutuelleRepository mutuelleRepository,
            RegionRepository regionRepository) {
        this.centreSanteRepository = centreSanteRepository;
        this.mutuelleCentreSanteRepository = mutuelleCentreSanteRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.regionRepository = regionRepository;
    }

    @Transactional
    public MutuelleCentreSanteResponse createCentreSanteForMutuelle(UUID mutuelleId,
            MutuelleCentreSanteRequest request) {
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new RuntimeException("Mutuelle non trouvée"));

        // Vérification de l'unicité du code
        centreSanteRepository.findByCodeAndDeletedAtIsNull(request.code())
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Un centre de santé avec le code '" + request.code() + "' existe déjà");
                });

        CentreSante centreSante = new CentreSante();
        centreSante.setNom(request.nom());
        centreSante.setCode(request.code());
        centreSante.setType(request.type());
        centreSante.setTelephone(request.telephone());
        centreSante.setStatut(StatutCentreSante.INACTIF);

        CentreSante savedCentre = centreSanteRepository.save(centreSante);

        MutuelleCentreSante association = new MutuelleCentreSante(mutuelle, savedCentre);
        mutuelleCentreSanteRepository.save(association);

        return MutuelleCentreSanteResponse.fromEntity(savedCentre);
    }

    public Page<MutuelleCentreSanteResponse> getCentresSanteByMutuelle(UUID mutuelleId, Pageable pageable) {
        List<MutuelleCentreSante> associations = mutuelleCentreSanteRepository.findByMutuelleId(mutuelleId);

        List<UUID> centreIds = associations.stream()
                .map(assoc -> assoc.getCentreSante().getId())
                .collect(Collectors.toList());

        if (centreIds.isEmpty()) {
            return Page.empty(pageable);
        }

        return centreSanteRepository.findByIdInAndDeletedAtIsNull(centreIds, pageable)
                .map(MutuelleCentreSanteResponse::fromEntity);
    }

    public MutuelleCentreSanteResponse getCentreSanteById(UUID mutuelleId, UUID centreSanteId) {
        if (!mutuelleCentreSanteRepository.existsByMutuelleIdAndCentreSanteId(mutuelleId, centreSanteId)) {
            throw new RuntimeException("Ce centre de santé n'est pas associé à votre mutuelle");
        }

        CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Centre de santé non trouvé"));

        return MutuelleCentreSanteResponse.fromEntity(centreSante);
    }

    @Transactional
    public MutuelleCentreSanteResponse updateCentreSante(UUID mutuelleId, UUID centreSanteId,
            MutuelleCentreSanteRequest request) {
        if (!mutuelleCentreSanteRepository.existsByMutuelleIdAndCentreSanteId(mutuelleId, centreSanteId)) {
            throw new RuntimeException("Ce centre de santé n'est pas associé à votre mutuelle");
        }

        CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Centre de santé non trouvé"));

        if (!centreSante.getCode().equals(request.code())) {
            centreSanteRepository.findByCodeAndDeletedAtIsNull(request.code())
                    .ifPresent(existing -> {
                        throw new IllegalArgumentException(
                                "Un centre de santé avec le code '" + request.code() + "' existe déjà");
                    });
        }

        centreSante.setNom(request.nom());
        centreSante.setCode(request.code());
        centreSante.setType(request.type());
        centreSante.setTelephone(request.telephone());
        centreSante.setUpdatedAt(LocalDateTime.now());
        CentreSante updated = centreSanteRepository.save(centreSante);

        return MutuelleCentreSanteResponse.fromEntity(updated);
    }

    @Transactional
    public void deleteCentreSanteAssociation(UUID mutuelleId, UUID centreSanteId) {
        if (!mutuelleCentreSanteRepository.existsByMutuelleIdAndCentreSanteId(mutuelleId, centreSanteId)) {
            throw new RuntimeException("Ce centre de santé n'est pas associé à votre mutuelle");
        }

        mutuelleCentreSanteRepository.deleteByMutuelleIdAndCentreSanteId(mutuelleId, centreSanteId);
    }

    /**
     * Récupère les centres de santé NON encore associés à la mutuelle
     * Avec filtres optionnels par nom et code
     */
    public Page<MutuelleCentreSanteResponse> getCentresSanteDisponibles(
            UUID mutuelleId,
            String nom,
            String code,
            Pageable pageable) {

        return centreSanteRepository.findCentresNonAssociesAvecFiltre(
                mutuelleId,
                nom,
                code,
                pageable)
                .map(MutuelleCentreSanteResponse::fromEntity);
    }

    /**
     * Associe plusieurs centres de santé à la mutuelle en une seule fois
     * Ignore les centres déjà associés
     */
    @Transactional
    public AssocierCentresSanteResponse associerPlusieursCentresSante(
            UUID mutuelleId,
            AssocierCentresSanteRequest request) {

        // Vérifier que la mutuelle existe
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new RuntimeException("Mutuelle non trouvée"));

        int nombreAssocies = 0;
        int nombreDejaAssocies = 0;
        List<String> centresDejaAssocies = new ArrayList<>();

        // Parcourir tous les centres de santé demandés
        for (UUID centreSanteId : request.centresSanteIds()) {
            // Vérifier que le centre existe
            CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                    .filter(c -> c.getDeletedAt() == null)
                    .orElse(null);

            if (centreSante == null) {
                // Centre non trouvé ou supprimé, on ignore
                continue;
            }

            // Vérifier si déjà associé
            boolean dejaAssocie = mutuelleCentreSanteRepository
                    .existsByMutuelleIdAndCentreSanteId(mutuelleId, centreSanteId);

            if (dejaAssocie) {
                nombreDejaAssocies++;
                centresDejaAssocies.add(centreSante.getNom() + " (" + centreSante.getCode() + ")");
            } else {
                // Créer l'association
                MutuelleCentreSante association = new MutuelleCentreSante(mutuelle, centreSante);
                mutuelleCentreSanteRepository.save(association);
                nombreAssocies++;
            }
        }

        String message = String.format(
                "%d centre(s) associé(s) avec succès. %d déjà associé(s).",
                nombreAssocies,
                nombreDejaAssocies);

        return new AssocierCentresSanteResponse(
                nombreAssocies,
                nombreDejaAssocies,
                centresDejaAssocies,
                message);
    }
}
