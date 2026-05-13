package com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CommuneService {
    CommuneResponse creerCommune(CommuneCreateRequest request);

    CommuneResponse modifierCommune(UUID id, CommuneUpdateRequest request);

    void supprimerCommune(UUID id);

    CommuneResponse getCommune(UUID id);

    Page<CommuneResponse> listerCommunes(Pageable pageable);

    List<CommuneResponse> listerToutesCommunes();
}
