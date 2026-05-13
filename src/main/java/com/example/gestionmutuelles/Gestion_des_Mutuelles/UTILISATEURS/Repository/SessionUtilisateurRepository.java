package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository;

import com.example.gestionmutuelles.Entity.SessionUtilisateur;
import com.example.gestionmutuelles.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionUtilisateurRepository extends JpaRepository<SessionUtilisateur, UUID> {
    Optional<SessionUtilisateur> findByTokenSession(String tokenSession);

    List<SessionUtilisateur> findByUser(User user);

    @Modifying
    @Query("DELETE FROM SessionUtilisateur s WHERE s.user.id = :userId")
    void deleteByUserId(@Param("userId") UUID userId);
}
