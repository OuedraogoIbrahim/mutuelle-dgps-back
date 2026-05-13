package com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FederationService {

    FederationResponse creerFederation(FederationCreateRequest request);

    FederationResponse modifierFederation(UUID id, FederationUpdateRequest request);

    FederationResponse getFederation(UUID id);

    Page<FederationResponse> listerFederations(String code, String nom, Pageable pageable);

    void supprimerFederation(UUID id);
}
