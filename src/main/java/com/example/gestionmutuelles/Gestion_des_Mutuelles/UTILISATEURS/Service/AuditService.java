package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import com.example.gestionmutuelles.Entity.LogsAudit;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.LogsAuditRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuditService {

    private final LogsAuditRepository logsAuditRepository;

    public AuditService(LogsAuditRepository logsAuditRepository) {
        this.logsAuditRepository = logsAuditRepository;
    }

    public void logAction(User user, String action, String module, String entiteType,
                          UUID entiteId, String valeursAvant, String valeursApres,
                          String ipAddress, StatutAudit statut, String messageErreur) {

        LogsAudit log = new LogsAudit();
        log.setUser(user);
        log.setAction(action);
        log.setModule(module);
        log.setEntiteType(entiteType);
        log.setEntiteId(entiteId);
        log.setValeursAvant(valeursAvant);
        log.setValeursApres(valeursApres);
        log.setIpAddress(ipAddress);
        log.setTimestamp(LocalDateTime.now());
        log.setStatut(statut);
        log.setMessageErreur(messageErreur);

        logsAuditRepository.save(log);
    }
}
