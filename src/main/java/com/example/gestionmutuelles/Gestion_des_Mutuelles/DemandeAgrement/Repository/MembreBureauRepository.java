package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository;

import com.example.gestionmutuelles.Entity.MembreBureau;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MembreBureauRepository extends JpaRepository<MembreBureau, UUID> {
    List<MembreBureau> findByDemandeAgrementIdOrderByCreatedAtAsc(UUID demandeAgrementId);
}
