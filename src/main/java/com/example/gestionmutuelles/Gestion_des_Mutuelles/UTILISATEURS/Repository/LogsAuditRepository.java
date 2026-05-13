package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository;

import com.example.gestionmutuelles.Entity.LogsAudit;
import com.example.gestionmutuelles.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface LogsAuditRepository extends JpaRepository<LogsAudit, UUID> {
    List<LogsAudit> findByUser(User user);

    @Modifying
    @Query("UPDATE LogsAudit l SET l.user = null WHERE l.user.id = :userId")
    void nullifyUserReference(@Param("userId") UUID userId);
}
