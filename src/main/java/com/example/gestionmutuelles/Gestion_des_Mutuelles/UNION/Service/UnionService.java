package com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UnionService {

    UnionResponse creerUnion(UnionCreateRequest request);

    UnionResponse modifierUnion(UUID id, UnionUpdateRequest request);

    UnionResponse getUnion(UUID id);

    Page<UnionResponse> listerUnions(String code, String intitule, Boolean statut, Pageable pageable);

    void supprimerUnion(UUID id); // Suppression logique

    UnionResponse activerUnion(UUID id);

    UnionResponse desactiverUnion(UUID id);
}
