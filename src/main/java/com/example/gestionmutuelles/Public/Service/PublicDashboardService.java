package com.example.gestionmutuelles.Public.Service;

import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.Union;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Enum.StatutDocument;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.repository.StructureAccompagnementRepository;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Repository.DocumentRepository;
import com.example.gestionmutuelles.Public.DTO.PublicDashboardStatsDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service pour les statistiques publiques du portail
 */
@Service
@Transactional(readOnly = true)
public class PublicDashboardService {

    private final MutuelleRepository mutuelleRepository;
    private final FederationRepository federationRepository;
    private final UnionRepository unionRepository;
    private final StructureAccompagnementRepository structureAccompagnementRepository;
    private final CentreSanteRepository centreSanteRepository;
    private final DocumentRepository documentRepository;

    public PublicDashboardService(
            MutuelleRepository mutuelleRepository,
            FederationRepository federationRepository,
            UnionRepository unionRepository,
            StructureAccompagnementRepository structureAccompagnementRepository,
            CentreSanteRepository centreSanteRepository,
            DocumentRepository documentRepository) {
        this.mutuelleRepository = mutuelleRepository;
        this.federationRepository = federationRepository;
        this.unionRepository = unionRepository;
        this.structureAccompagnementRepository = structureAccompagnementRepository;
        this.centreSanteRepository = centreSanteRepository;
        this.documentRepository = documentRepository;
    }

    /**
     * Récupère les statistiques pour le portail public
     * 
     * @return PublicDashboardStatsDTO contenant les statistiques
     */
    public PublicDashboardStatsDTO getStatistics() {
        // Mutuelles Communautaires
        long mutuellesCommunautairesAgreees = mutuelleRepository
                .countByTypeAndEstAgreee(TypeMutuelle.COMMUNAUTAIRE, true);
        long mutuellesCommunautairesNonAgreees = mutuelleRepository
                .countByTypeAndEstAgreee(TypeMutuelle.COMMUNAUTAIRE, false);

        // Mutuelles Professionnelles
        long mutuellesProfessionnellesAgreees = mutuelleRepository
                .countByTypeAndEstAgreee(TypeMutuelle.PROFESSIONNELLE, true);
        long mutuellesProfessionnellesNonAgreees = mutuelleRepository
                .countByTypeAndEstAgreee(TypeMutuelle.PROFESSIONNELLE, false);

        // Fédérations agrées (numéroDimmatriculation et numeroArrete not null)
        long federationsAgreees = federationRepository
                .countByNumeroImmatriculationIsNotNullAndNumeroArreteIsNotNull();

        // Unions agrées (numéroDimmatriculation et numeroArrete not null)
        long unionsAgreees = unionRepository
                .countByNumeroImmatriculationIsNotNullAndNumeroArreteIsNotNull();

        // Structures d'appui
        long structuresAppui = structureAccompagnementRepository.count();

        // Centres de santé
        long centresSante = centreSanteRepository.count();

        // Documentation
        long documentation = documentRepository.countByStatut(StatutDocument.PUBLIE);

        return new PublicDashboardStatsDTO(
                mutuellesCommunautairesAgreees,
                mutuellesCommunautairesNonAgreees,
                mutuellesProfessionnellesAgreees,
                mutuellesProfessionnellesNonAgreees,
                federationsAgreees,
                unionsAgreees,
                structuresAppui,
                centresSante,
                documentation);
    }
}
