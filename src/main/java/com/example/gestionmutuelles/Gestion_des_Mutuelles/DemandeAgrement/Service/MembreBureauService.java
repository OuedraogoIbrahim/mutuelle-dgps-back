package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service;

import com.example.gestionmutuelles.Entity.MembreBureau;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.MembreBureauRepository;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class MembreBureauService {
    private final MembreBureauRepository membreBureauRepository;

    public MembreBureauService(MembreBureauRepository membreBureauRepository) {
        this.membreBureauRepository = membreBureauRepository;
    }

    /**
     * Ajoute un seul membre du bureau pour une demande d'agrément
     * 
     * @param nom                        le nom du membre
     * @param prenom                     le prénom du membre
     * @param telephone                  le téléphone du membre
     * @param fonction                   la fonction du membre (Président,
     *                                   Trésorier, etc.)
     * @param cassierJudFile             le fichier du casier judiciaire (optionnel)
     * @param demandeAgrementId          l'id de la demande d'agrément
     * @param typeSoumettant             le type de soumettant (MUTUELLE, UNION,
     *                                   FEDERATION)
     * @param estAuConseilAdministration indique si le membre appartient au conseil
     *                                   d'administration
     * @return le membre créé
     */
    @Transactional
    public MembreBureau ajouterMembre(String nom, String prenom, String telephone, String fonction,
            String cassierJudiaireUrl, UUID demandeAgrementId, TypeSoumettant typeSoumettant,
            Boolean estAuConseilAdministration) {

        MembreBureau membre = MembreBureau.builder()
                .nom(nom)
                .prenom(prenom)
                .telephone(telephone)
                .fonction(fonction)
                .cassierJudiaireUrl(cassierJudiaireUrl)
                .appartientConseilAdministration(estAuConseilAdministration != null ? estAuConseilAdministration : true)
                .type(typeSoumettant)
                .demandeAgrementId(demandeAgrementId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return membreBureauRepository.save(membre);
    }
}
