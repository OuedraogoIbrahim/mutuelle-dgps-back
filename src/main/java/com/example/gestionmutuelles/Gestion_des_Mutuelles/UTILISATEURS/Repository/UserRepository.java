package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository;

import com.example.gestionmutuelles.Entity.Role;
import com.example.gestionmutuelles.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Boolean existsByEmail(String email);

    Boolean existsByUsername(String username);

    Boolean existsByRole(Role role);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.role LEFT JOIN FETCH u.mutuelle LEFT JOIN FETCH u.centreSante WHERE u.id = :id")
    Optional<User> findByIdWithRole(@Param("id") UUID id);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.role LEFT JOIN FETCH u.mutuelle LEFT JOIN FETCH u.centreSante")
    java.util.List<User> findAllWithRole();

    /**
     * Récupère tous les utilisateurs associés à une mutuelle
     */
    @Query("SELECT u FROM User u WHERE u.mutuelle.id = :mutuelleId")
    List<User> findByMutuelleId(@Param("mutuelleId") UUID mutuelleId);

    /**
     * Récupère tous les utilisateurs associés à une fédération
     */
    @Query("SELECT u FROM User u WHERE u.federation.id = :federationId")
    List<User> findByFederationId(@Param("federationId") UUID federationId);

    /**
     * Récupère tous les utilisateurs associés à une union
     */
    @Query("SELECT u FROM User u WHERE u.union.id = :unionId")
    List<User> findByUnionId(@Param("unionId") UUID unionId);

    /**
     * Récupère tous les utilisateurs associés à une structure d'accompagnement
     */
    @Query("SELECT u FROM User u WHERE u.structureAppui.id = :structureAppuiId")
    List<User> findByStructureAppuiId(@Param("structureAppuiId") UUID structureAppuiId);

    /**
     * Récupère tous les utilisateurs avec un rôle spécifique par nom
     */
    @Query("SELECT u FROM User u JOIN u.role r WHERE r.nom = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);
}
