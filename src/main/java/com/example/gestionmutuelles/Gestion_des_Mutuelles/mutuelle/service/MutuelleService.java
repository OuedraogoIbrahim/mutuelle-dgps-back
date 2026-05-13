package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuelleCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuelleResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuelleUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuellesListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface MutuelleService {

    MutuelleResponse creerMutuelle(MutuelleCreateRequest request);

    MutuelleResponse modifierMutuelle(String id, MutuelleUpdateRequest request);

    MutuelleResponse toggleStatutMutuelle(String id);

    MutuelleResponse getMutuelle(String id);

    MutuellesListResponse listerMutuelles(UUID regionId, UUID unionId, String estAgreee, UUID structureId,
            String code, String nom, String type, Pageable pageable);

    List<MutuelleResponse> listerToutesMutuelles();
}
