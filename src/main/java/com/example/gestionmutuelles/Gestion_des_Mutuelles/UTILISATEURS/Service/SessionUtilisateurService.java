package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import com.example.gestionmutuelles.Entity.SessionUtilisateur;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.SessionUtilisateurRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SessionUtilisateurService {

    private final SessionUtilisateurRepository sessionRepository;
    private final AuditService auditService;

    public SessionUtilisateurService(SessionUtilisateurRepository sessionRepository, AuditService auditService) {
        this.sessionRepository = sessionRepository;
        this.auditService = auditService;
    }

    public SessionUtilisateur createSession(SessionUtilisateur session) {
        SessionUtilisateur saved = sessionRepository.save(session);

        // ⚡ Passage de l'enum StatutAudit.SUCCES
        auditService.logAction(
                session.getUser(),             // utilisateur connecté
                "LOGIN",                       // action
                "SESSION",                     // module
                "SessionUtilisateur",          // entité
                saved.getId(),                 // id de la session
                null,                          // valeurs avant
                saved.toString(),              // valeurs après
                session.getIpAddress(),        // IP
                StatutAudit.SUCCES,            // <-- ENUM
                null                           // message d'erreur
        );

        return saved;
    }

    public List<SessionUtilisateur> getUserSessions(User user) {
        return sessionRepository.findByUser(user);
    }
}
