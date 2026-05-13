package com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.service;

import com.example.gestionmutuelles.Entity.ConfigurationApplication;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.dto.ConfigurationResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.dto.ConfigurationUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.repository.ConfigurationApplicationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service pour gérer la configuration globale de l'application
 */
@Service
public class ConfigurationApplicationService {

    private final ConfigurationApplicationRepository repository;

    // Clés de configuration
    private static final String CLE_NOM_APPLICATION = "nom_application";
    private static final String CLE_EMAIL = "email";
    private static final String CLE_TELEPHONE = "telephone";
    private static final String CLE_TWITTER = "twitter";
    private static final String CLE_LINKEDIN = "linkedin";
    private static final String CLE_FACEBOOK = "facebook";
    private static final String CLE_ADRESSE = "adresse";
    private static final String CLE_NUMERO_ORDRE_IMMATRICULATION = "numero_ordre_immatriculation";
    private static final String CLE_DELAI_VALIDITE_ACTUALITE = "delai_validite_actualite";

    public ConfigurationApplicationService(ConfigurationApplicationRepository repository) {
        this.repository = repository;
    }

    /**
     * Récupère toute la configuration de l'application
     */
    @Transactional
    public ConfigurationResponse getConfiguration() {
        // Récupérer toutes les configurations
        Map<String, String> configMap = new HashMap<>();
        List<ConfigurationApplication> configs = repository.findAll();

        for (ConfigurationApplication config : configs) {
            configMap.put(config.getCle(), config.getValeur());
        }

        // Mapper vers le DTO de réponse
        ConfigurationResponse response = new ConfigurationResponse();
        response.setNomApplication(configMap.get(CLE_NOM_APPLICATION));
        response.setEmail(configMap.get(CLE_EMAIL));
        response.setTelephone(configMap.get(CLE_TELEPHONE));
        response.setTwitter(configMap.get(CLE_TWITTER));
        response.setLinkedin(configMap.get(CLE_LINKEDIN));
        response.setFacebook(configMap.get(CLE_FACEBOOK));
        response.setAdresse(configMap.get(CLE_ADRESSE));
        response.setDelaiValiditeActualite(configMap.get(CLE_DELAI_VALIDITE_ACTUALITE));

        // Prendre la date de mise à jour la plus récente
        Instant latestUpdate = configs.stream()
                .map(ConfigurationApplication::getUpdatedAt)
                .max(Instant::compareTo)
                .orElse(Instant.now());
        response.setUpdatedAt(latestUpdate);

        return response;
    }

    /**
     * Met à jour la configuration de l'application
     */
    @Transactional
    public ConfigurationResponse updateConfiguration(ConfigurationUpdateRequest request) {
        // Mettre à jour chaque configuration
        updateConfigValue(CLE_NOM_APPLICATION, request.getNomApplication());
        updateConfigValue(CLE_EMAIL, request.getEmail());
        updateConfigValue(CLE_TELEPHONE, request.getTelephone());
        updateConfigValue(CLE_TWITTER, request.getTwitter());
        updateConfigValue(CLE_LINKEDIN, request.getLinkedin());
        updateConfigValue(CLE_FACEBOOK, request.getFacebook());
        updateConfigValue(CLE_ADRESSE, request.getAdresse());
        updateConfigValue(CLE_DELAI_VALIDITE_ACTUALITE, request.getDelaiValiditeActualite());

        // Retourner la configuration mise à jour
        return getConfiguration();
    }

    /**
     * Met à jour une valeur de configuration
     */
    private void updateConfigValue(String cle, String valeur) {
        ConfigurationApplication config = repository.findByCle(cle)
                .orElseGet(() -> {
                    ConfigurationApplication newConfig = new ConfigurationApplication();
                    newConfig.setCle(cle);
                    return newConfig;
                });

        config.setValeur(valeur);
        repository.save(config);
    }

    /**
     * Récupère une valeur de configuration par sa clé
     */
    public String getConfigValue(String cle) {
        return repository.findByCle(cle)
                .map(ConfigurationApplication::getValeur)
                .orElse(null);
    }

    /**
     * Initialise les configurations par défaut si elles n'existent pas
     */
    @Transactional
    public void initializeDefaultConfigurations() {
        String[] cles = {
                CLE_NOM_APPLICATION,
                CLE_EMAIL,
                CLE_TELEPHONE,
                CLE_TWITTER,
                CLE_LINKEDIN,
                CLE_FACEBOOK,
                CLE_ADRESSE
        };

        for (String cle : cles) {
            if (!repository.existsByCle(cle)) {
                ConfigurationApplication config = new ConfigurationApplication(cle, null);
                repository.save(config);
            }
        }

        // Initialiser le compteur d'immatriculation s'il n'existe pas
        if (!repository.existsByCle(CLE_NUMERO_ORDRE_IMMATRICULATION)) {
            ConfigurationApplication config = new ConfigurationApplication(
                    CLE_NUMERO_ORDRE_IMMATRICULATION,
                    "1",
                    true // estModifiable = true au départ, deviendra false après première utilisation
            );
            repository.save(config);
        }
    }
}
