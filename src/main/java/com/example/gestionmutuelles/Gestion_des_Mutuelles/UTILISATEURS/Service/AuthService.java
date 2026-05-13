package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import com.example.gestionmutuelles.Config.JwtTokenProvider;
import com.example.gestionmutuelles.Entity.SessionUtilisateur;
import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AuthLoginRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AuthLoginResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AdherentLoginRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AdherentLoginResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.UserDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.RoleDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.SessionUtilisateurRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Enum.StatutUser;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AdherentRepository adherentRepository;
    private final SessionUtilisateurRepository sessionRepository;
    private final JwtTokenProvider tokenProvider;
    private final AuditService auditService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
            AdherentRepository adherentRepository,
            SessionUtilisateurRepository sessionRepository,
            JwtTokenProvider tokenProvider,
            AuditService auditService) {
        this.userRepository = userRepository;
        this.adherentRepository = adherentRepository;
        this.sessionRepository = sessionRepository;
        this.tokenProvider = tokenProvider;
        this.auditService = auditService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public AuthLoginResponse login(AuthLoginRequest request, String ipAddress, String userType) throws Exception {
        // Récupérer l'utilisateur AVEC ses relations (role, mutuelle, centreSante)
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new Exception("Les informations sont invalides"));

        // Charger l'utilisateur avec toutes ses relations
        user = userRepository.findByIdWithRole(user.getId())
                .orElseThrow(() -> new Exception("Erreur lors du chargement des données utilisateur"));

        // Vérification du mot de passe
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                    null, null, ipAddress, StatutAudit.ECHEC, "Mot de passe incorrect");
            throw new Exception("Les informations sont invalides");
        }

        // Vérification du statut
        if (user.getStatut() != StatutUser.ACTIF) {
            auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                    null, null, ipAddress, StatutAudit.ECHEC, "Compte désactivé");
            throw new Exception("Compte désactivé");
        }

        // Vérification du type d'utilisateur (si spécifié)
        if (userType != null && user.getRole() != null) {
            String roleName = user.getRole().getNom();

            // Log pour debug
            System.out.println(">>> VALIDATION CONNEXION: userType=" + userType + ", roleName=" + roleName);

            if ("ADMIN".equals(userType)) {
                // Les admins doivent avoir le rôle SUPER_ADMIN ou ADMIN_DGPS
                if (!roleName.equals("SUPER_ADMIN") && !roleName.equals("ADMIN_DGPS")) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Rôle non autorisé pour connexion admin");
                    throw new Exception("Les informations sont invalides");
                }
            } else if ("MUTUELLE".equals(userType)) {
                // Les mutuelles doivent avoir le rôle GESTIONNAIRE_MUTUELLE
                if (!roleName.equals("GESTIONNAIRE_MUTUELLE")) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Rôle non autorisé pour connexion mutuelle");
                    throw new Exception("Les informations sont invalides");
                }
            } else if ("CENTRE".equals(userType)) {
                // Les centres de santé doivent avoir le rôle AGENT_CENTRE
                if (!roleName.equals("AGENT_CENTRE")) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Rôle non autorisé pour connexion centre de santé");
                    throw new Exception("Les informations sont invalides");
                }
                // Vérifier que l'utilisateur est bien lié à un centre de santé
                if (user.getCentreSanteId() == null) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Aucun centre de santé associé");
                    throw new Exception("Aucun centre de santé associé à ce compte");
                }
            } else if ("COTEMS".equals(userType)) {
                // Les utilisateurs COTEMS doivent avoir le rôle SECRETARIAT_COTEMS,
                // UTILISATEUR_COTEMS ou VALIDATEUR_AGREMENT
                if (!roleName.equals("SECRETARIAT_COTEMS")
                        && !roleName.equals("UTILISATEUR_COTEMS")
                        && !roleName.equals("VALIDATEUR_AGREMENT")) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Rôle non autorisé pour connexion COTEMS");
                    throw new Exception("Les informations sont invalides");
                }
            } else if ("FEDERATION".equals(userType)) {
                // Les utilisateurs Fédération doivent avoir le rôle UTILISATEUR_FEDERATION
                if (!roleName.equals("UTILISATEUR_FEDERATION")) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Rôle non autorisé pour connexion Fédération");
                    throw new Exception("Les informations sont invalides");
                }
                // Vérifier que l'utilisateur est bien lié à une fédération
                if (user.getFederationId() == null) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Aucune fédération associée");
                    throw new Exception("Aucune fédération associée à ce compte");
                }
            } else if ("UNION".equals(userType)) {
                // Les utilisateurs Union doivent avoir le rôle UTILISATEUR_UNION
                if (!roleName.equals("UTILISATEUR_UNION")) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Rôle non autorisé pour connexion Union");
                    throw new Exception("Les informations sont invalides");
                }
                // Vérifier que l'utilisateur est bien lié à une union
                if (user.getUnionId() == null) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Aucune union associée");
                    throw new Exception("Aucune union associée à ce compte");
                }
            } else if ("STRUCTURE".equals(userType)) {
                // Les utilisateurs Structure Faitière doivent avoir le rôle
                // UTILISATEUR_STRUCTURE_APPUI
                if (!roleName.equals("UTILISATEUR_STRUCTURE_APPUI")) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Rôle non autorisé pour connexion Structure Faitière");
                    throw new Exception("Les informations sont invalides");
                }
                // Vérifier que l'utilisateur est bien lié à une structure faitière
                if (user.getStructureAppuiId() == null) {
                    auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                            null, null, ipAddress, StatutAudit.ECHEC,
                            "Accès refusé - Aucune structure faitière associée");
                    throw new Exception("Aucune structure faitière associée à ce compte");
                }
            }
        }

        // Génération du JWT
        String token = tokenProvider.generateToken(user);

        // Création de la session utilisateur
        SessionUtilisateur session = new SessionUtilisateur();
        session.setUser(user);
        session.setTokenSession(token);
        session.setDateDebut(LocalDateTime.now());
        session.setActif(true);
        session.setIpAddress(ipAddress);
        sessionRepository.save(session);

        // Audit du succès
        auditService.logAction(user, "LOGIN", "AUTH", "User", user.getId(),
                null, null, ipAddress, StatutAudit.SUCCES, null);

        // Conversion User -> UserDTO avec Role complet
        RoleDTO roleDTO = null;
        if (user.getRole() != null) {
            roleDTO = new RoleDTO(
                    user.getRole().getId(),
                    user.getRole().getNom(),
                    user.getRole().getDescription(),
                    user.getRole().getActif());
        }

        UserDTO userDTO = new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getNom(),
                user.getPrenom(),
                roleDTO,
                user.getMutuelleId(),
                user.getCentreSanteId(),
                user.getStatut() != null ? user.getStatut().name() : null);

        // Charger les informations de la mutuelle si l'utilisateur est lié à une
        // mutuelle
        if (user.getMutuelle() != null) {
            userDTO.setMutuelleNom(user.getMutuelle().getNom());
            userDTO.setMutuelleCode(user.getMutuelle().getCode());
            userDTO.setMutuelleMontantCotisation(user.getMutuelle().getMontantCotisation());
            userDTO.setMutuelleDureeObservationMois(user.getMutuelle().getDureeObservationMois());
        }

        // Charger les informations du centre de santé si l'utilisateur est lié à un
        // centre
        if (user.getCentreSante() != null) {
            userDTO.setCentreSanteNom(user.getCentreSante().getNom());
            userDTO.setCentreSanteCode(user.getCentreSante().getCode());
        }

        // Charger les IDs des organisations associées
        if (user.getFederationId() != null) {
            userDTO.setFederationId(user.getFederationId());
        }
        if (user.getUnionId() != null) {
            userDTO.setUnionId(user.getUnionId());
        }
        if (user.getStructureAppuiId() != null) {
            userDTO.setStructureAppuiId(user.getStructureAppuiId());
        }

        // Calculer la date et heure d'expiration du token
        Long expiresInSeconds = 3600L;
        LocalDateTime expirationDateTime = LocalDateTime.now().plusSeconds(expiresInSeconds);
        String expiresAt = expirationDateTime.atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        return new AuthLoginResponse(token, null, expiresInSeconds, expiresAt, userDTO);
    }

    /**
     * Connexion pour les adhérents mobiles
     * Authentification par nom, prenom et matricule
     */
    public AdherentLoginResponse loginAdherent(AdherentLoginRequest request, String ipAddress) throws Exception {
        // Trimmer les valeurs pour supprimer les espaces parasites
        String matricule = request.getMatricule() != null ? request.getMatricule().trim() : null;
        String nom = request.getNom() != null ? request.getNom().trim() : null;
        String prenom = request.getPrenom() != null ? request.getPrenom().trim() : null;
        
        // Logs pour déboguer
        System.out.println("🔍 Login Adhérent - Recherche avec:");
        System.out.println("   Matricule: '" + matricule + "'");
        System.out.println("   Nom: '" + nom + "'");
        System.out.println("   Prenom: '" + prenom + "'");
        
        // Récupérer l'adhérent par matricule, nom et prenom (case insensitive)
        Adherent adherent = adherentRepository.findByMatriculeAndNomAndPrenomIgnoreCase(
                matricule,
                nom,
                prenom)
                .orElseThrow(() -> {
                    System.err.println("❌ Adhérent NON TROUVÉ avec matricule=" + matricule + ", nom=" + nom + ", prenom=" + prenom);
                    return new Exception("Les informations d'adhérent sont invalides");
                });

        // Vérification du statut
        System.out.println("✅ Adhérent trouvé: ID=" + adherent.getId() + ", Statut=" + adherent.getStatut());
        if (adherent.getStatut() == null || !adherent.getStatut().equals("ACTIF")) {
            System.err.println("❌ Adhérent trouvé mais INACTIF: Statut=" + adherent.getStatut());
            throw new Exception("Le compte adhérent n'est pas actif");
        }

        // Génération du JWT token pour adhérent
        String token = tokenProvider.generateTokenForAdherent(
                adherent.getId(),
                adherent.getEmail(),
                adherent.getLocalite() != null ? adherent.getLocalite().getMutuelleId() : null);

        // Calculer la date et heure d'expiration du token
        Long expiresInSeconds = 3600L;
        LocalDateTime expirationDateTime = LocalDateTime.now().plusSeconds(expiresInSeconds);
        String expiresAt = expirationDateTime.atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        // Création de l'AdherentDTO pour la réponse
        AdherentDTO adherentDTO = new AdherentDTO();
        adherentDTO.setId(adherent.getId());
        adherentDTO.setMatricule(adherent.getMatricule());
        adherentDTO.setNom(adherent.getNom());
        adherentDTO.setPrenom(adherent.getPrenom());
        adherentDTO.setEmail(adherent.getEmail());
        adherentDTO.setTelephone(adherent.getTelephone());
        adherentDTO.setStatut(adherent.getStatut());
        adherentDTO.setDateAdhesion(adherent.getDateAdhesion());

        return new AdherentLoginResponse(token, expiresInSeconds, expiresAt, adherentDTO);
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }
}
