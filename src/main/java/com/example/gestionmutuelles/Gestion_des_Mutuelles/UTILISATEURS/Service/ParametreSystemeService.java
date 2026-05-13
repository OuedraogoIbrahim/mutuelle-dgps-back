package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import com.example.gestionmutuelles.Entity.ParametreSysteme;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.ParametreSystemeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ParametreSystemeService {

    private final ParametreSystemeRepository paramRepository;
    private final AuditService auditService;

    public ParametreSystemeService(ParametreSystemeRepository paramRepository, AuditService auditService) {
        this.paramRepository = paramRepository;
        this.auditService = auditService;
    }

    public ParametreSysteme createParametre(ParametreSysteme param, String ipAddress) {
        ParametreSysteme saved = paramRepository.save(param);

        // ⚡ On passe maintenant l'enum StatutAudit.SUCCES
        auditService.logAction(
                null,                      // pas d'utilisateur connecté pour ce cas
                "CREATE",                  // action
                "PARAMETRES",              // module
                "ParametreSysteme",        // entité
                saved.getId(),             // id de l'entité
                null,                      // valeurs avant
                param.toString(),          // valeurs après
                ipAddress,                 // IP
                StatutAudit.SUCCES,        // <-- ENUM, pas String
                null                       // message erreur
        );

        return saved;
    }

    public ParametreSysteme getParametreById(UUID id) {
        return paramRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paramètre non trouvé"));
    }

    public List<ParametreSysteme> getAllParametres() {
        return paramRepository.findAll();
    }
}
