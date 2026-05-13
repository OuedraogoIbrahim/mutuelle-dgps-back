package com.example.gestionmutuelles.Config;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Aspect
@Component
public class AuditAspect {

    private final AuditService auditService;

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("@annotation(auditAnnotation)")
    public Object logAudit(ProceedingJoinPoint joinPoint, Audit auditAnnotation) throws Throwable {
        Object result;
        User user = null;
        StatutAudit statut = StatutAudit.SUCCES;
        String valeursAvant = null;
        String valeursApres = null;
        UUID entiteId = null;
        String messageErreur = null;

        // Récupérer IP du client si disponible
        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String ipAddress = request != null ? request.getRemoteAddr() : "UNKNOWN";

        try {
            // Si possible récupérer l’utilisateur depuis les arguments
            for (Object arg : joinPoint.getArgs()) {
                if (arg instanceof User) {
                    user = (User) arg;
                    entiteId = user.getId();
                    valeursAvant = user.toString();
                }
            }

            // Exécution de la méthode
            result = joinPoint.proceed();

            // Valeurs après exécution
            if (result instanceof User) {
                User userResult = (User) result;
                entiteId = userResult.getId();
                valeursApres = userResult.toString();
            }

        } catch (Exception e) {
            statut = StatutAudit.ECHEC;
            messageErreur = e.getMessage();
            throw e; // on relance l’exception pour que le comportement reste normal
        } finally {
            // Log audit
            auditService.logAction(
                    user,
                    auditAnnotation.action(),
                    auditAnnotation.module(),
                    auditAnnotation.entite(),
                    entiteId,
                    valeursAvant,
                    valeursApres,
                    ipAddress,
                    statut,
                    messageErreur
            );
        }

        return result;
    }
}
