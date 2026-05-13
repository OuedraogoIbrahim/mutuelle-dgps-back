package com.example.gestionmutuelles.Mutuelle.Actualite.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service de stockage des images d'actualités
 */
@Service
public class ActualiteFileStorageService {

    private final Path fileStorageLocation;
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB

    public ActualiteFileStorageService(@Value("${file.storage.actualites-dir}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (IOException ex) {
            throw new RuntimeException("Impossible de créer le répertoire de stockage des actualités.", ex);
        }
    }

    /**
     * Stocke une image d'actualité
     */
    public String storeFile(MultipartFile file) {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            // Vérifier les caractères invalides
            if (originalFileName.contains("..")) {
                throw new RuntimeException(
                        "Le nom du fichier contient une séquence de chemin invalide : " + originalFileName);
            }

            // Vérifier l'extension
            String fileExtension = getFileExtension(originalFileName);
            if (!isAllowedExtension(fileExtension)) {
                throw new RuntimeException(
                        "Type de fichier non autorisé. Extensions acceptées : " + ALLOWED_IMAGE_EXTENSIONS);
            }

            // Vérifier la taille
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new RuntimeException(
                        "La taille du fichier dépasse la limite autorisée de " + (MAX_FILE_SIZE / 1024 / 1024) + " MB");
            }

            // Générer un nom unique
            String fileName = UUID.randomUUID().toString() + "_" + originalFileName;

            // Copier le fichier
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Impossible de stocker le fichier " + originalFileName + ". Veuillez réessayer.",
                    ex);
        }
    }

    /**
     * Supprime un fichier
     */
    public void deleteFile(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new RuntimeException("Impossible de supprimer le fichier " + fileName, ex);
        }
    }

    /**
     * Extrait l'extension d'un fichier
     */
    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? "" : fileName.substring(dotIndex + 1).toLowerCase();
    }

    /**
     * Vérifie si l'extension est autorisée
     */
    private boolean isAllowedExtension(String extension) {
        return ALLOWED_IMAGE_EXTENSIONS.contains(extension.toLowerCase());
    }
}
