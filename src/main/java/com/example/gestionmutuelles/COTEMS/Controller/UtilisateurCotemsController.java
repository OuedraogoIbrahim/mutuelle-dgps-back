package com.example.gestionmutuelles.COTEMS.Controller;

import com.example.gestionmutuelles.Entity.Role;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.RoleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller COTEMS pour la gestion des utilisateurs COTEMS
 * Accessible uniquement au rôle SECRETARIAT_COTEMS
 */
@RestController
@RequestMapping("/api/v1/cotems/utilisateurs")
@PreAuthorize("hasRole('SECRETARIAT_COTEMS')")
public class UtilisateurCotemsController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UtilisateurCotemsController(
            UserRepository userRepository,
            RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    /**
     * Lister tous les utilisateurs avec le rôle UTILISATEUR_COTEMS et ADMIN_DGPS
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> listerUtilisateursCotems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nom") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            // Récupérer les rôles UTILISATEUR_COTEMS et ADMIN_DGPS
            Optional<Role> roleCotemsOptional = roleRepository.findByNom("UTILISATEUR_COTEMS");
            Optional<Role> roleAdminDgpsOptional = roleRepository.findByNom("ADMIN_DGPS");

            if (roleCotemsOptional.isEmpty() && roleAdminDgpsOptional.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Les rôles UTILISATEUR_COTEMS et ADMIN_DGPS n'existent pas");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            // Récupérer tous les utilisateurs avec leurs rôles
            List<User> tousLesUsers = userRepository.findAllWithRole();

            // Filtrer par rôle UTILISATEUR_COTEMS ou ADMIN_DGPS
            List<User> usersCotems = tousLesUsers.stream()
                    .filter(user -> user.getRole() != null && ((roleCotemsOptional.isPresent()
                            && user.getRole().getId().equals(roleCotemsOptional.get().getId())) ||
                            (roleAdminDgpsOptional.isPresent()
                                    && user.getRole().getId().equals(roleAdminDgpsOptional.get().getId()))))
                    .collect(Collectors.toList());

            // Tri
            Comparator<User> comparator = getComparator(sortBy, sortDir);
            usersCotems.sort(comparator);

            // Pagination manuelle
            int start = page * size;
            int end = Math.min(start + size, usersCotems.size());

            List<User> usersPaginated = usersCotems.subList(
                    Math.min(start, usersCotems.size()),
                    end);

            // Mapper vers DTO
            List<Map<String, Object>> usersDTO = usersPaginated.stream()
                    .map(this::mapUserToDTO)
                    .collect(Collectors.toList());

            // Créer la réponse paginée
            Page<Map<String, Object>> pageResult = new PageImpl<>(
                    usersDTO,
                    PageRequest.of(page, size),
                    usersCotems.size());

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", pageResult.getContent());
            result.put("currentPage", pageResult.getNumber());
            result.put("totalItems", pageResult.getTotalElements());
            result.put("totalPages", pageResult.getTotalPages());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des utilisateurs COTEMS");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer un utilisateur COTEMS par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUtilisateurById(@PathVariable UUID id) {
        try {
            Optional<User> userOptional = userRepository.findByIdWithRole(id);

            if (userOptional.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Utilisateur non trouvé");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            User user = userOptional.get();

            // Vérifier que l'utilisateur a bien le rôle UTILISATEUR_COTEMS
            if (user.getRole() == null || !user.getRole().getNom().equals("UTILISATEUR_COTEMS")) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Cet utilisateur n'a pas le rôle UTILISATEUR_COTEMS");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", mapUserToDTO(user));

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de l'utilisateur");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Mapper User vers DTO
     */
    private Map<String, Object> mapUserToDTO(User user) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", user.getId());
        dto.put("username", user.getUsername());
        dto.put("email", user.getEmail());
        dto.put("nom", user.getNom());
        dto.put("prenom", user.getPrenom());
        dto.put("telephone", user.getTelephone());
        dto.put("statut", user.getStatut());
        dto.put("emailVerifie", user.getEmailVerifie());
        dto.put("createdAt", user.getCreatedAt());
        dto.put("updatedAt", user.getUpdatedAt());

        // Role
        if (user.getRole() != null) {
            Map<String, Object> roleDTO = new HashMap<>();
            roleDTO.put("id", user.getRole().getId());
            roleDTO.put("nom", user.getRole().getNom());
            roleDTO.put("description", user.getRole().getDescription());
            dto.put("role", roleDTO);
        }

        return dto;
    }

    /**
     * Obtenir le comparateur pour le tri
     */
    private Comparator<User> getComparator(String sortBy, String sortDir) {
        Comparator<User> comparator;

        switch (sortBy.toLowerCase()) {
            case "email":
                comparator = Comparator.comparing(User::getEmail, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
                break;
            case "prenom":
                comparator = Comparator.comparing(User::getPrenom, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
                break;
            case "username":
                comparator = Comparator.comparing(User::getUsername,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
                break;
            case "createdat":
                comparator = Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "nom":
            default:
                comparator = Comparator.comparing(User::getNom, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
                break;
        }

        return sortDir.equalsIgnoreCase("desc") ? comparator.reversed() : comparator;
    }
}
