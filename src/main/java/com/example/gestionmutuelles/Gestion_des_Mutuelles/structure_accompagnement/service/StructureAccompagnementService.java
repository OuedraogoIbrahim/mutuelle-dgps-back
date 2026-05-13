package com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StructureAccompagnementService {

    StructureAccompagnementResponse creerStructure(StructureAccompagnementCreateRequest request);

    StructureAccompagnementResponse modifierStructure(String id, StructureAccompagnementUpdateRequest request);

    StructureAccompagnementResponse toggleStatutStructure(String id);

    StructureAccompagnementResponse getStructure(String id);

    Page<StructureAccompagnementResponse> listerStructures(Pageable pageable);

    List<StructureAccompagnementResponse> listerToutesStructures();
}
