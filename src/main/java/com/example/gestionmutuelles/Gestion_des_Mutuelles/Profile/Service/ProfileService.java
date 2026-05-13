package com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.Service;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.DTO.ChangePasswordRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.DTO.ProfileResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.DTO.UpdateProfileRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Récupère le profil de l'utilisateur connecté
     */
    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        return mapToProfileResponse(user);
    }

    /**
     * Met à jour le profil de l'utilisateur connecté
     */
    @Transactional
    public ProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // Mise à jour des champs modifiables
        if (request.getNom() != null) {
            user.setNom(request.getNom());
        }
        if (request.getPrenom() != null) {
            user.setPrenom(request.getPrenom());
        }
        if (request.getEmail() != null) {
            // Vérifier que l'email n'est pas déjà utilisé par un autre utilisateur
            if (!request.getEmail().equals(user.getEmail())) {
                userRepository.findByEmail(request.getEmail()).ifPresent(existingUser -> {
                    if (!existingUser.getId().equals(userId)) {
                        throw new DataIntegrityViolationException("Cet email est déjà utilisé");
                    }
                });
                user.setEmail(request.getEmail());
                user.setEmailVerifie(false); // Réinitialiser la vérification email
            }
        }
        if (request.getTelephone() != null) {
            user.setTelephone(request.getTelephone());
        }
        if (request.getPhotoUrl() != null) {
            user.setPhotoUrl(request.getPhotoUrl());
        }

        user.setUpdatedAt(LocalDateTime.now());
        User updatedUser = userRepository.save(user);

        return mapToProfileResponse(updatedUser);
    }

    /**
     * Change le mot de passe de l'utilisateur connecté
     */
    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        // Validation : nouveau mot de passe et confirmation doivent correspondre
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Le nouveau mot de passe et la confirmation ne correspondent pas");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // Vérification de l'ancien mot de passe
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("L'ancien mot de passe est incorrect");
        }

        // Mise à jour du mot de passe
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    /**
     * Mapper de User vers ProfileResponse
     */
    private ProfileResponse mapToProfileResponse(User user) {
        ProfileResponse response = new ProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setNom(user.getNom());
        response.setPrenom(user.getPrenom());
        response.setTelephone(user.getTelephone());
        response.setPhotoUrl(user.getPhotoUrl());
        response.setStatut(user.getStatut().name());
        response.setDerniereConnexion(user.getDerniereConnexion());
        response.setDateCreationCompte(user.getDateCreationCompte());
        response.setEmailVerifie(user.getEmailVerifie());

        // Mapper le rôle
        if (user.getRole() != null) {
            ProfileResponse.RoleInfo roleInfo = new ProfileResponse.RoleInfo(
                    user.getRole().getId(),
                    user.getRole().getNom(),
                    user.getRole().getDescription());
            response.setRole(roleInfo);
        }

        // Mapper la mutuelle
        if (user.getMutuelle() != null) {
            Mutuelle mutuelle = user.getMutuelle();
            ProfileResponse.MutuelleInfo mutuelleInfo = new ProfileResponse.MutuelleInfo(
                    mutuelle.getId(),
                    mutuelle.getNom(),
                    mutuelle.getCode(),
                    mutuelle.getAbbreviation());
            response.setMutuelle(mutuelleInfo);
        }

        // Mapper le centre de santé
        if (user.getCentreSante() != null) {
            CentreSante centreSante = user.getCentreSante();
            ProfileResponse.CentreSanteInfo centreSanteInfo = new ProfileResponse.CentreSanteInfo(
                    centreSante.getId(),
                    centreSante.getNom(),
                    centreSante.getCode());
            response.setCentreSante(centreSanteInfo);
        }

        return response;
    }
}
