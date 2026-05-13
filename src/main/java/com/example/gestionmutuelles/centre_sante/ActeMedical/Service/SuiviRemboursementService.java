package com.example.gestionmutuelles.centre_sante.ActeMedical.Service;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.BordereauRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.SuiviRemboursementMutuelleResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.Tuple;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SuiviRemboursementService {

    private final BordereauRepository bordereauRepository;
    private final EntityManager entityManager;

    public SuiviRemboursementService(BordereauRepository bordereauRepository, EntityManager entityManager) {
        this.bordereauRepository = bordereauRepository;
        this.entityManager = entityManager;
    }

    /**
     * Récupère l'utilisateur connecté depuis le principal JWT
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User) authentication.getPrincipal();
        }
        throw new EntityNotFoundException("Utilisateur non trouvé dans le contexte d'authentification");
    }

    /**
     * Récupère l'ID du centre de santé de l'utilisateur connecté
     */
    private UUID getCurrentCentreSanteId() {
        User user = getCurrentUser();
        if (user.getCentreSante() == null) {
            throw new IllegalStateException("L'utilisateur n'est pas associé à un centre de santé");
        }
        return user.getCentreSante().getId();
    }

    /**
     * Récupère le suivi des remboursements pour toutes les mutuelles liées au
     * centre de santé
     */
    public List<SuiviRemboursementMutuelleResponse> getSuiviRemboursements() {
        UUID centreSanteId = getCurrentCentreSanteId();

        // Requête SQL native pour calculer les statistiques par mutuelle
        String sql = """
                    SELECT
                        BIN_TO_UUID(m.id) as mutuelleId,
                        m.nom as mutuelleNom,
                        m.code as mutuelleCode,
                        COUNT(b.id) as nombreBordereaux,
                        COUNT(CASE WHEN b.statut = 'ENVOYE' THEN 1 END) as nombreBordereauxEnAttente,
                        COUNT(CASE WHEN b.statut = 'VALIDE' THEN 1 END) as nombreBordereauxValides,
                        COUNT(CASE WHEN b.statut = 'PARTIELLEMENT_PAYE' THEN 1 END) as nombreBordereauxPartiellementPayes,
                        COUNT(CASE WHEN b.statut = 'REMBOURSE' THEN 1 END) as nombreBordereauxRembourses,
                        COALESCE(SUM(CASE WHEN b.statut IN ('VALIDE', 'PARTIELLEMENT_PAYE', 'REMBOURSE') THEN b.montant_total ELSE 0 END), 0) as montantTotalDu,
                        COALESCE(SUM(CASE WHEN b.statut IN ('VALIDE', 'PARTIELLEMENT_PAYE', 'REMBOURSE') THEN b.montant_paye ELSE 0 END), 0) as montantPaye,
                        COALESCE(SUM(CASE WHEN b.statut IN ('VALIDE', 'PARTIELLEMENT_PAYE', 'REMBOURSE') THEN b.montant_total - b.montant_paye ELSE 0 END), 0) as montantRestant
                    FROM mutuelles m
                    INNER JOIN bordereau b ON b.mutuelle_id = m.id
                    WHERE b.centre_sante_id = UUID_TO_BIN(:centreSanteId)
                      AND b.statut IN ('ENVOYE', 'VALIDE', 'PARTIELLEMENT_PAYE', 'REMBOURSE')
                    GROUP BY m.id, m.nom, m.code
                    ORDER BY m.nom
                """;

        List<Tuple> results = entityManager.createNativeQuery(sql, Tuple.class)
                .setParameter("centreSanteId", centreSanteId.toString())
                .getResultList();

        return results.stream()
                .map(tuple -> new SuiviRemboursementMutuelleResponse(
                        UUID.fromString(tuple.get("mutuelleId", String.class)),
                        tuple.get("mutuelleNom", String.class),
                        tuple.get("mutuelleCode", String.class),
                        ((Number) tuple.get("nombreBordereaux")).intValue(),
                        ((Number) tuple.get("nombreBordereauxEnAttente")).intValue(),
                        ((Number) tuple.get("nombreBordereauxValides")).intValue(),
                        ((Number) tuple.get("nombreBordereauxPartiellementPayes")).intValue(),
                        ((Number) tuple.get("nombreBordereauxRembourses")).intValue(),
                        (BigDecimal) tuple.get("montantTotalDu"),
                        (BigDecimal) tuple.get("montantPaye"),
                        (BigDecimal) tuple.get("montantRestant")))
                .collect(Collectors.toList());
    }

    /**
     * Récupère le suivi des remboursements pour une mutuelle spécifique
     */
    public SuiviRemboursementMutuelleResponse getSuiviRemboursementMutuelle(UUID mutuelleId) {
        UUID centreSanteId = getCurrentCentreSanteId();

        String sql = """
                    SELECT
                        BIN_TO_UUID(m.id) as mutuelleId,
                        m.nom as mutuelleNom,
                        m.code as mutuelleCode,
                        COUNT(b.id) as nombreBordereaux,
                        COUNT(CASE WHEN b.statut = 'ENVOYE' THEN 1 END) as nombreBordereauxEnAttente,
                        COUNT(CASE WHEN b.statut = 'VALIDE' THEN 1 END) as nombreBordereauxValides,
                        COUNT(CASE WHEN b.statut = 'PARTIELLEMENT_PAYE' THEN 1 END) as nombreBordereauxPartiellementPayes,
                        COUNT(CASE WHEN b.statut = 'REMBOURSE' THEN 1 END) as nombreBordereauxRembourses,
                        COALESCE(SUM(CASE WHEN b.statut IN ('VALIDE', 'PARTIELLEMENT_PAYE', 'REMBOURSE') THEN b.montant_total ELSE 0 END), 0) as montantTotalDu,
                        COALESCE(SUM(CASE WHEN b.statut IN ('VALIDE', 'PARTIELLEMENT_PAYE', 'REMBOURSE') THEN b.montant_paye ELSE 0 END), 0) as montantPaye,
                        COALESCE(SUM(CASE WHEN b.statut IN ('VALIDE', 'PARTIELLEMENT_PAYE') THEN b.montant_total - b.montant_paye ELSE 0 END), 0) as montantRestant
                    FROM mutuelles m
                    LEFT JOIN bordereau b ON b.mutuelle_id = m.id
                        AND b.centre_sante_id = UUID_TO_BIN(:centreSanteId)
                        AND b.statut IN ('ENVOYE', 'VALIDE', 'PARTIELLEMENT_PAYE', 'REMBOURSE')
                    WHERE m.id = UUID_TO_BIN(:mutuelleId)
                    GROUP BY m.id, m.nom, m.code
                """;

        List<Tuple> results = entityManager.createNativeQuery(sql, Tuple.class)
                .setParameter("centreSanteId", centreSanteId.toString())
                .setParameter("mutuelleId", mutuelleId.toString())
                .getResultList();

        if (results.isEmpty()) {
            throw new EntityNotFoundException("Mutuelle non trouvée");
        }

        Tuple tuple = results.get(0);
        return new SuiviRemboursementMutuelleResponse(
                UUID.fromString(tuple.get("mutuelleId", String.class)),
                tuple.get("mutuelleNom", String.class),
                tuple.get("mutuelleCode", String.class),
                ((Number) tuple.get("nombreBordereaux")).intValue(),
                ((Number) tuple.get("nombreBordereauxEnAttente")).intValue(),
                ((Number) tuple.get("nombreBordereauxValides")).intValue(),
                ((Number) tuple.get("nombreBordereauxPartiellementPayes")).intValue(),
                ((Number) tuple.get("nombreBordereauxRembourses")).intValue(),
                (BigDecimal) tuple.get("montantTotalDu"),
                (BigDecimal) tuple.get("montantPaye"),
                (BigDecimal) tuple.get("montantRestant"));
    }
}
