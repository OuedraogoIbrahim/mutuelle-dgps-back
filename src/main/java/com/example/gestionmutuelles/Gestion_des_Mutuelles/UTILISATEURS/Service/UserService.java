package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import com.example.gestionmutuelles.Entity.Role;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutAudit;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.RoleDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.UserDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.LogsAuditRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.RoleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.SessionUtilisateurRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuditService auditService;
    private final EmailService emailService;
    private final LogsAuditRepository logsAuditRepository;
    private final SessionUtilisateurRepository sessionRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository,
            AuditService auditService, EmailService emailService, LogsAuditRepository logsAuditRepository,
            SessionUtilisateurRepository sessionRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.auditService = auditService;
        this.emailService = emailService;
        this.logsAuditRepository = logsAuditRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Génère un mot de passe fort avec 16 caractères contenant:
     * - Majuscules, minuscules, chiffres et caractères spéciaux
     */
    private String genererMotDePasseFort() {
        String majuscules = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String minuscules = "abcdefghijklmnopqrstuvwxyz";
        String chiffres = "0123456789";
        String caracteresSpeciaux = "@#$%&*!?-_+=()[]{}";
        String tousCaracteres = majuscules + minuscules + chiffres + caracteresSpeciaux;

        java.security.SecureRandom random = new java.security.SecureRandom();
        StringBuilder motDePasse = new StringBuilder(16);

        // Garantir au moins un caractère de chaque type
        motDePasse.append(majuscules.charAt(random.nextInt(majuscules.length())));
        motDePasse.append(minuscules.charAt(random.nextInt(minuscules.length())));
        motDePasse.append(chiffres.charAt(random.nextInt(chiffres.length())));
        motDePasse.append(caracteresSpeciaux.charAt(random.nextInt(caracteresSpeciaux.length())));

        // Compléter avec 12 caractères aléatoires
        for (int i = 4; i < 16; i++) {
            motDePasse.append(tousCaracteres.charAt(random.nextInt(tousCaracteres.length())));
        }

        // Mélanger les caractères pour plus de sécurité
        char[] tableauCaracteres = motDePasse.toString().toCharArray();
        for (int i = tableauCaracteres.length - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            char temp = tableauCaracteres[index];
            tableauCaracteres[index] = tableauCaracteres[i];
            tableauCaracteres[i] = temp;
        }

        return new String(tableauCaracteres);
    }

    // Création d'un utilisateur
    public User createUser(User user, String ipAddress) {
        // Validation des champs obligatoires
        validateRequiredFields(user);

        // Générer l'ID UUID
        user.setId(UUID.randomUUID());

        // Générer un mot de passe fort
        String motDePasseTemporaire = genererMotDePasseFort();

        // Sauvegarder le mot de passe en clair pour l'email (avant hash)
        String motDePasseClair = motDePasseTemporaire;

        // Hash du mot de passe
        user.setPasswordHash(passwordEncoder.encode(motDePasseTemporaire));

        // Vérifie le rôle
        Role role = roleRepository.findById(user.getRole().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé"));
        user.setRole(role);

        // Si le rôle est AGENT_CENTRE, vérifier et lier le centre de santé
        if ("AGENT_CENTRE".equals(role.getNom())) {
            if (user.getCentreSanteId() == null) {
                throw new IllegalArgumentException(
                        "Un centre de santé doit être spécifié pour un utilisateur avec le rôle AGENT_CENTRE.");
            }
            // La liaison se fait automatiquement via setCentreSanteId() dans l'entité User
        }

        // Si le rôle est UTILISATEUR_FEDERATION, vérifier et lier la fédération
        if ("UTILISATEUR_FEDERATION".equals(role.getNom())) {
            if (user.getFederationId() == null) {
                throw new IllegalArgumentException(
                        "Une fédération doit être spécifiée pour un utilisateur avec le rôle UTILISATEUR_FEDERATION.");
            }
            // La liaison se fait automatiquement via setFederationId() dans l'entité User
        }

        // Si le rôle est UTILISATEUR_UNION, vérifier et lier l'union
        if ("UTILISATEUR_UNION".equals(role.getNom())) {
            if (user.getUnionId() == null) {
                throw new IllegalArgumentException(
                        "Une union doit être spécifiée pour un utilisateur avec le rôle UTILISATEUR_UNION.");
            }
            // La liaison se fait automatiquement via setUnionId() dans l'entité User
        }

        // Si le rôle est UTILISATEUR_STRUCTURE_APPUI, vérifier et lier la structure
        // d'appui
        if ("UTILISATEUR_STRUCTURE_APPUI".equals(role.getNom())) {
            if (user.getStructureAppuiId() == null) {
                throw new IllegalArgumentException(
                        "Une structure d'appui doit être spécifiée pour un utilisateur avec le rôle UTILISATEUR_STRUCTURE_APPUI.");
            }
            // La liaison se fait automatiquement via setStructureAppuiId() dans l'entité
            // User
        }

        User savedUser = userRepository.save(user);

        // Envoyer l'email de bienvenue avec les identifiants
        System.out.println("📧 APPEL ENVOI EMAIL pour l'utilisateur: " + savedUser.getUsername() + " - Rôle: "
                + savedUser.getRole().getNom());
        emailService.envoyerEmailBienvenue(
                savedUser.getEmail(),
                savedUser.getNom(),
                savedUser.getPrenom(),
                savedUser.getUsername(),
                motDePasseClair,
                savedUser.getRole().getNom());
        System.out.println("📧 APPEL ENVOI EMAIL TERMINÉ (async)");

        // Audit - temporairement désactivé (toString() n'est pas JSON valide)
        /*
         * auditService.logAction(
         * savedUser,
         * "CREATE",
         * "USER",
         * "User",
         * savedUser.getId(),
         * null,
         * user.toString(),
         * ipAddress,
         * StatutAudit.SUCCES,
         * null);
         */

        return savedUser;
    }

    // Mise à jour d'un utilisateur
    public User updateUser(UUID id, User userDetails, String ipAddress) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        // Vérifier les doublons email (en excluant l'utilisateur actuel)
        if (userDetails.getEmail() != null && !userDetails.getEmail().equals(user.getEmail())) {
            if (userRepository.findByEmail(userDetails.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Cet email est déjà utilisé.");
            }
        }

        // Vérifier les doublons username (en excluant l'utilisateur actuel)
        if (userDetails.getUsername() != null && !userDetails.getUsername().equals(user.getUsername())) {
            if (userRepository.findByUsername(userDetails.getUsername()).isPresent()) {
                throw new IllegalArgumentException("Ce nom d'utilisateur existe déjà.");
            }
        }

        user.setNom(userDetails.getNom());
        user.setPrenom(userDetails.getPrenom());
        user.setEmail(userDetails.getEmail());
        user.setUsername(userDetails.getUsername());
        user.setTelephone(userDetails.getTelephone());

        // Mettre à jour uniquement si fourni
        if (userDetails.getPhotoUrl() != null) {
            user.setPhotoUrl(userDetails.getPhotoUrl());
        }
        if (userDetails.getStatut() != null) {
            user.setStatut(userDetails.getStatut());
        }

        // Déterminer le rôle pour savoir quel ID mettre à jour
        String roleName = null;
        if (userDetails.getRole() != null) {
            Role role = roleRepository.findById(userDetails.getRole().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé"));
            user.setRole(role);
            roleName = role.getNom();
        } else if (user.getRole() != null) {
            roleName = user.getRole().getNom();
        }

        // Mettre à jour les IDs selon le rôle
        if ("AGENT_CENTRE".equals(roleName)) {
            if (userDetails.getCentreSanteId() != null) {
                user.setCentreSanteId(userDetails.getCentreSanteId());
            }
            if (user.getCentreSanteId() == null) {
                throw new IllegalArgumentException(
                        "Un centre de santé doit être spécifié pour un utilisateur avec le rôle AGENT_CENTRE.");
            }
            // Nettoyer les autres IDs
            user.setMutuelleId(null);
            user.setFederationId(null);
            user.setUnionId(null);
            user.setStructureAppuiId(null);
        } else if ("UTILISATEUR_FEDERATION".equals(roleName)) {
            if (userDetails.getFederationId() != null) {
                user.setFederationId(userDetails.getFederationId());
            }
            if (user.getFederationId() == null) {
                throw new IllegalArgumentException(
                        "Une fédération doit être spécifiée pour un utilisateur avec le rôle UTILISATEUR_FEDERATION.");
            }
            // Nettoyer les autres IDs
            user.setMutuelleId(null);
            user.setCentreSanteId(null);
            user.setUnionId(null);
            user.setStructureAppuiId(null);
        } else if ("UTILISATEUR_UNION".equals(roleName)) {
            if (userDetails.getUnionId() != null) {
                user.setUnionId(userDetails.getUnionId());
            }
            if (user.getUnionId() == null) {
                throw new IllegalArgumentException(
                        "Une union doit être spécifiée pour un utilisateur avec le rôle UTILISATEUR_UNION.");
            }
            // Nettoyer les autres IDs
            user.setMutuelleId(null);
            user.setCentreSanteId(null);
            user.setFederationId(null);
            user.setStructureAppuiId(null);
        } else if ("UTILISATEUR_STRUCTURE_APPUI".equals(roleName)) {
            if (userDetails.getStructureAppuiId() != null) {
                user.setStructureAppuiId(userDetails.getStructureAppuiId());
            }
            if (user.getStructureAppuiId() == null) {
                throw new IllegalArgumentException(
                        "Une structure d'appui doit être spécifiée pour un utilisateur avec le rôle UTILISATEUR_STRUCTURE_APPUI.");
            }
            // Nettoyer les autres IDs
            user.setMutuelleId(null);
            user.setCentreSanteId(null);
            user.setFederationId(null);
            user.setUnionId(null);
        } else {
            // Pour les autres rôles, mettre à jour les IDs normalement
            if (userDetails.getMutuelleId() != null) {
                user.setMutuelleId(userDetails.getMutuelleId());
            }
            if (userDetails.getCentreSanteId() != null) {
                user.setCentreSanteId(userDetails.getCentreSanteId());
            }
        }

        User updatedUser = userRepository.save(user);

        // Audit
        auditService.logAction(
                updatedUser,
                "UPDATE",
                "USER",
                "User",
                updatedUser.getId(),
                null,
                null,
                ipAddress,
                StatutAudit.SUCCES,
                null);

        return updatedUser;
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
    }

    @Transactional(readOnly = true)
    public UserDTO getUserDTOById(UUID id) {
        User user = userRepository.findByIdWithRole(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        return mapToDTO(user);
    }

    @Transactional(readOnly = true)
    public Page<UserDTO> getAllUsers(String nom, String email, String statut, String role, Pageable pageable) {
        List<UserDTO> allUsers = userRepository.findAllWithRole().stream()
                .map(this::mapToDTO)
                .filter(user -> nom == null || nom.isEmpty() ||
                        (user.getNom() != null && user.getNom().toLowerCase().contains(nom.toLowerCase())) ||
                        (user.getPrenom() != null && user.getPrenom().toLowerCase().contains(nom.toLowerCase())))
                .filter(user -> email == null || email.isEmpty() ||
                        (user.getEmail() != null && user.getEmail().toLowerCase().contains(email.toLowerCase())))
                .filter(user -> statut == null || statut.isEmpty() ||
                        (user.getStatut() != null && user.getStatut().equalsIgnoreCase(statut)))
                .filter(user -> role == null || role.isEmpty() ||
                        (user.getRole() != null && user.getRole().getNom() != null
                                && user.getRole().getNom().equalsIgnoreCase(role)))
                .collect(Collectors.toList());

        // Pagination manuelle
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allUsers.size());
        List<UserDTO> pageContent = allUsers.subList(start, end);

        return new PageImpl<>(pageContent, pageable, allUsers.size());
    }

    /**
     * Convertit un User en UserDTO avec les infos de mutuelle et centre de santé
     */
    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setTelephone(user.getTelephone());
        dto.setPhotoUrl(user.getPhotoUrl());
        dto.setStatut(user.getStatut() != null ? user.getStatut().name() : null);
        dto.setDerniereConnexion(user.getDerniereConnexion());
        dto.setDateCreationCompte(user.getDateCreationCompte());
        dto.setEmailVerifie(user.getEmailVerifie());

        // Mapper le rôle
        if (user.getRole() != null) {
            RoleDTO roleDTO = new RoleDTO();
            roleDTO.setId(user.getRole().getId());
            roleDTO.setNom(user.getRole().getNom());
            roleDTO.setDescription(user.getRole().getDescription());
            dto.setRole(roleDTO);
        }

        // Mapper la mutuelle si présente
        if (user.getMutuelle() != null) {
            dto.setMutuelleId(user.getMutuelle().getId());
            dto.setMutuelleNom(user.getMutuelle().getNom());
            dto.setMutuelleCode(user.getMutuelle().getCode());
        }

        // Mapper le centre de santé si présent
        if (user.getCentreSante() != null) {
            dto.setCentreSanteId(user.getCentreSante().getId());
            dto.setCentreSanteNom(user.getCentreSante().getNom());
            dto.setCentreSanteCode(user.getCentreSante().getCode());
        }

        // Mapper les IDs d'organisation
        dto.setFederationId(user.getFederationId());
        dto.setUnionId(user.getUnionId());
        dto.setStructureAppuiId(user.getStructureAppuiId());

        return dto;
    }

    // Méthode de validation des champs obligatoires
    private void validateRequiredFields(User user) {
        StringBuilder errors = new StringBuilder();

        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            errors.append("Le nom d'utilisateur est obligatoire. ");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            errors.append("L'email est obligatoire. ");
        } else if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            errors.append("L'email n'est pas valide. ");
        }
        if (user.getNom() == null || user.getNom().trim().isEmpty()) {
            errors.append("Le nom est obligatoire. ");
        }
        if (user.getPrenom() == null || user.getPrenom().trim().isEmpty()) {
            errors.append("Le prénom est obligatoire. ");
        }
        if (user.getRole() == null || user.getRole().getId() == null) {
            errors.append("Le rôle est obligatoire. ");
        }
        if (user.getStatut() == null) {
            errors.append("Le statut est obligatoire. ");
        }

        if (errors.length() > 0) {
            throw new IllegalArgumentException(errors.toString().trim());
        }
    }

    // Changer le statut d'un utilisateur (inverse automatiquement)
    public User changeUserStatut(UUID id, String ipAddress) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        // Inverser le statut actuel
        com.example.gestionmutuelles.Enum.StatutUser nouveauStatut = user
                .getStatut() == com.example.gestionmutuelles.Enum.StatutUser.ACTIF
                        ? com.example.gestionmutuelles.Enum.StatutUser.INACTIF
                        : com.example.gestionmutuelles.Enum.StatutUser.ACTIF;

        user.setStatut(nouveauStatut);
        User updatedUser = userRepository.save(user);

        // Audit
        auditService.logAction(
                updatedUser,
                "CHANGE_STATUS",
                "USER",
                "User",
                updatedUser.getId(),
                null,
                null,
                ipAddress,
                StatutAudit.SUCCES,
                null);

        return updatedUser;
    }

    // Supprimer un utilisateur
    @Transactional
    public void deleteUser(UUID id, String ipAddress) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        System.out.println("🗑️ SUPPRESSION UTILISATEUR - Début du processus");
        System.out.println("   ID: " + id);
        System.out.println("   Utilisateur: " + user.getUsername());

        // 1. Supprimer toutes les sessions actives de l'utilisateur
        System.out.println("   ➤ Suppression des sessions...");
        sessionRepository.deleteByUserId(id);
        System.out.println("   ✅ Sessions supprimées");

        // 2. Mettre à null les références utilisateur dans les logs d'audit
        // Cela permet de conserver l'historique des logs même après suppression de
        // l'utilisateur
        System.out.println("   ➤ Nettoyage des logs d'audit...");
        logsAuditRepository.nullifyUserReference(id);
        System.out.println("   ✅ Logs d'audit nettoyés");

        // 3. Maintenant on peut supprimer l'utilisateur
        System.out.println("   ➤ Suppression de l'utilisateur...");
        userRepository.delete(user);
        System.out.println("   ✅ Utilisateur supprimé");

        // 4. Log de suppression après la suppression
        System.out.println("✅ SUPPRESSION UTILISATEUR - Terminée");
        auditService.logAction(
                null, // user est déjà supprimé, on passe null
                "DELETE",
                "USER",
                "User",
                id,
                null,
                null,
                ipAddress,
                StatutAudit.SUCCES,
                "Utilisateur supprimé avec nettoyage des sessions et logs");
    }

    // Réinitialiser le mot de passe d'un utilisateur
    public User resetPassword(UUID id, String ipAddress) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        // Générer un nouveau mot de passe fort
        String nouveauMotDePasse = genererMotDePasseFort();

        // Hash du nouveau mot de passe
        user.setPasswordHash(passwordEncoder.encode(nouveauMotDePasse));
        User updatedUser = userRepository.save(user);

        // Envoyer l'email avec le nouveau mot de passe
        emailService.envoyerEmailResetPassword(
                updatedUser.getEmail(),
                updatedUser.getNom(),
                updatedUser.getPrenom(),
                updatedUser.getUsername(),
                nouveauMotDePasse,
                updatedUser.getRole().getNom());

        // Audit
        auditService.logAction(
                updatedUser,
                "RESET_PASSWORD",
                "USER",
                "User",
                updatedUser.getId(),
                null,
                null,
                ipAddress,
                StatutAudit.SUCCES,
                null);

        return updatedUser;
    }
}
