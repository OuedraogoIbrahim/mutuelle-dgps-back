package com.example.gestionmutuelles.Gestion_des_Mutuelles.region.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface RegionService {

    RegionResponse creerRegion(RegionCreateRequest request);

    RegionResponse modifierRegion(UUID id, RegionUpdateRequest request);

    RegionResponse getRegion(UUID id);

    List<RegionResponse> listerRegions();

    void supprimerRegion(UUID id);
}
