package com.example.gestionmutuelles.Gestion_des_Mutuelles.province.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceImportResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceUpdateRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ProvinceService {
    ProvinceResponse creerProvince(ProvinceCreateRequest request);

    ProvinceResponse modifierProvince(UUID id, ProvinceUpdateRequest request);

    ProvinceResponse getProvince(UUID id);

    List<ProvinceResponse> listerProvinces();

    void supprimerProvince(UUID id);

    byte[] exporterProvincesEnExcel();

    ProvinceImportResponse importerProvincesDepuisExcel(MultipartFile file);
}

