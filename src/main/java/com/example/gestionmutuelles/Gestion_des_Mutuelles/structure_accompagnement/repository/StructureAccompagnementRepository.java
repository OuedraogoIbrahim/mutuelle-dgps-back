package com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.repository;

import com.example.gestionmutuelles.Entity.StructureAccompagnement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface StructureAccompagnementRepository extends JpaRepository<StructureAccompagnement, UUID> {

    boolean existsBySigle(String sigle);
}
