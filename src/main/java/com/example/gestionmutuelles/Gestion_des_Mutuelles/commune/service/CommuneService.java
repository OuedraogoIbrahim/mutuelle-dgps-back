package com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneImportResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface CommuneService {
    CommuneResponse creerCommune(CommuneCreateRequest request);

    CommuneResponse modifierCommune(UUID id, CommuneUpdateRequest request);

    void supprimerCommune(UUID id);

    CommuneResponse getCommune(UUID id);

    Page<CommuneResponse> listerCommunes(Pageable pageable);

    List<CommuneResponse> listerToutesCommunes();

    byte[] exporterCommunesEnExcel();

    CommuneImportResponse importerCommunesDepuisExcel(MultipartFile file);
}

