package com.example.gestionmutuelles.Public.Service;

import com.example.gestionmutuelles.Entity.ConfigurationApplication;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.repository.ConfigurationApplicationRepository;
import com.example.gestionmutuelles.Public.DTO.PublicConfigurationDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PublicConfigurationService {

    private final ConfigurationApplicationRepository configurationRepository;

    public PublicConfigurationService(ConfigurationApplicationRepository configurationRepository) {
        this.configurationRepository = configurationRepository;
    }

    /**
     * Récupère toutes les configurations sauf numero_ordre_immatriculation
     */
    public List<PublicConfigurationDTO> getAllPublicConfigurations() {
        return configurationRepository.findAll().stream()
                .filter(config -> !"numero_ordre_immatriculation".equals(config.getCle()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Conversion ConfigurationApplication → PublicConfigurationDTO
     */
    private PublicConfigurationDTO toDTO(ConfigurationApplication config) {
        return new PublicConfigurationDTO(
                config.getCle(),
                config.getValeur(),
                config.getEstModifiable(),
                config.getCreatedAt(),
                config.getUpdatedAt());
    }
}
