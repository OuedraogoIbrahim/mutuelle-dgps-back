package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.ReferentielItemDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.ReferentielPageDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface InitiativeMutualisteService {

    /**
     * Crée une nouvelle initiative mutualiste
     */
    InitiativeMutualisteResponse creerInitiativeMutualiste(InitiativeMutualisteCreateRequest request);

    /**
     * Modifie une initiative mutualiste existante
     */
    InitiativeMutualisteResponse modifierInitiativeMutualiste(String id, InitiativeMutualisteUpdateRequest request);

    /**
     * Récupère une initiative mutualiste par son ID
     */
    InitiativeMutualisteResponse getInitiativeMutualiste(String id);

    /**
     * Liste toutes les initiatives mutualistes paginées
     */
    Page<InitiativeMutualisteResponse> listerInitiativesMutualistes(Pageable pageable);

    /**
     * Liste les initiatives mutualistes avec filtres
     */
    Page<InitiativeMutualisteResponse> listerInitiativesMutualistesFiltrées(
            String code,
            String nom,
            String categorie,
            UUID regionId,
            Pageable pageable);

    /**
     * Supprime une initiative mutualiste
     */
    void supprimerInitiativeMutualiste(String id);

    /**
     * Liste tous les référentiels : mutuelles d'initiative, unions non agréées et
     * fédérations non agréées avec filtres optionnels et statistiques
     */
    ReferentielPageDTO listerTousLesReferentiels(String type, String nom, Pageable pageable);

    /**
     * Récupère une initiative par son ID et son type (MUTUELLE, FEDERATION, UNION)
     */
    Object getInitiativeByType(String id, String type);

    /**
     * Modifie une initiative par son ID et son type (MUTUELLE, FEDERATION, UNION)
     */
    Object modifierInitiativeByType(String id, String type, java.util.Map<String, Object> requestBody);
}
