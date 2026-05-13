package com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Service;

import com.example.gestionmutuelles.Entity.Document;
import com.example.gestionmutuelles.Enum.StatutDocument;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.DTO.DocumentDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Repository.DocumentRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;

    @Value("${app.base-url}")
    private String baseUrl;

    public DocumentService(DocumentRepository documentRepository, FileStorageService fileStorageService) {
        this.documentRepository = documentRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public DocumentDTO uploadDocument(String titre, String description, MultipartFile file, UUID userId) {
        // Sauvegarder le fichier
        String fileName = fileStorageService.storeFile(file);

        // Créer l'entité Document
        Document document = new Document();
        // Pas besoin de setId(), JPA le génère automatiquement avec @GeneratedValue
        document.setTitre(titre);
        document.setDescription(description);
        document.setCheminFichier(fileName);
        document.setNomFichierOriginal(file.getOriginalFilename());
        document.setTypeFichier(file.getContentType());
        document.setTailleFichier(file.getSize());
        document.setStatut(StatutDocument.BROUILLON);
        document.setCreePar(userId);
        document.setModifiePar(userId);

        Document savedDocument = documentRepository.save(document);
        return mapToDTO(savedDocument);
    }

    @Transactional
    public DocumentDTO updateDocument(UUID id, String titre, String description, UUID userId) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé"));

        if (titre != null)
            document.setTitre(titre);
        if (description != null)
            document.setDescription(description);
        document.setModifiePar(userId);

        Document updatedDocument = documentRepository.save(document);
        return mapToDTO(updatedDocument);
    }

    @Transactional
    public DocumentDTO changerStatut(UUID id, StatutDocument nouveauStatut, UUID userId) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé"));

        document.setStatut(nouveauStatut);
        document.setModifiePar(userId);

        Document updatedDocument = documentRepository.save(document);
        return mapToDTO(updatedDocument);
    }

    @Transactional
    public void deleteDocument(UUID id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé"));

        // Supprimer le fichier physique
        fileStorageService.deleteFile(document.getCheminFichier());

        // Supprimer l'enregistrement en base
        documentRepository.delete(document);
    }

    public DocumentDTO getDocumentById(UUID id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé"));
        return mapToDTO(document);
    }

    public List<DocumentDTO> getAllDocuments() {
        return documentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DocumentDTO> getDocumentsByStatut(StatutDocument statut) {
        return documentRepository.findByStatut(statut).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DocumentDTO> getDocumentsByUser(UUID userId) {
        return documentRepository.findByCreePar(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DocumentDTO> searchDocuments(String titre) {
        return documentRepository.findByTitreContainingIgnoreCase(titre).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private DocumentDTO mapToDTO(Document document) {
        DocumentDTO dto = new DocumentDTO();
        dto.setId(document.getId());
        dto.setTitre(document.getTitre());
        dto.setDescription(document.getDescription());
        
        // Construire l'URL complète du document
        if (document.getCheminFichier() != null && !document.getCheminFichier().isEmpty()) {
            String documentUrl = baseUrl + "/uploads/documents/" + document.getCheminFichier();
            dto.setCheminFichier(documentUrl);
        } else {
            dto.setCheminFichier(null);
        }
        
        dto.setNomFichierOriginal(document.getNomFichierOriginal());
        dto.setTypeFichier(document.getTypeFichier());
        dto.setTailleFichier(document.getTailleFichier());
        dto.setStatut(document.getStatut());
        dto.setDateCreation(document.getDateCreation());
        dto.setDateModification(document.getDateModification());
        dto.setCreePar(document.getCreePar());
        dto.setModifiePar(document.getModifiePar());
        return dto;
    }
}
