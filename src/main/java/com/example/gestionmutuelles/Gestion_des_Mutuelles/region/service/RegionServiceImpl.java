package com.example.gestionmutuelles.Gestion_des_Mutuelles.region.service;

import com.example.gestionmutuelles.Entity.Region;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionImportResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RegionServiceImpl implements RegionService {

    private final RegionRepository repository;
    private final ProvinceRepository provinceRepository;
    private final MutuelleRepository mutuelleRepository;

    public RegionServiceImpl(RegionRepository repository,
            ProvinceRepository provinceRepository,
            MutuelleRepository mutuelleRepository) {
        this.repository = repository;
        this.provinceRepository = provinceRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    @Override
    @Transactional
    public RegionResponse creerRegion(RegionCreateRequest request) {
        // Vérification de l'unicité du nom
        if (repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une région avec le nom " + request.getNom() + " existe déjà");
        }

        Region region = new Region();
        region.setNom(request.getNom());
        region.setCode(request.getCode());

        Region saved = repository.save(region);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public RegionResponse modifierRegion(UUID id, RegionUpdateRequest request) {
        Region region = getEntity(id);

        // Vérifier si le nouveau nom n'est pas déjà utilisé par une autre région
        if (!region.getNom().equals(request.getNom()) && repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une région avec le nom " + request.getNom() + " existe déjà");
        }

        region.setNom(request.getNom());
        region.setCode(request.getCode());

        return mapToResponse(region);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public RegionResponse getRegion(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public List<RegionResponse> listerRegions() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void supprimerRegion(UUID id) {
        Region region = getEntity(id);

        // Vérifier les dépendances avant suppression
        List<String> dependances = new ArrayList<>();

        long nombreProvinces = provinceRepository.countByRegionId(id);
        if (nombreProvinces > 0) {
            dependances.add(nombreProvinces + " province(s)");
        }

        long nombreMutuelles = mutuelleRepository.countByRegionId(id);
        if (nombreMutuelles > 0) {
            dependances.add(nombreMutuelles + " mutuelle(s)");
        }

        if (!dependances.isEmpty()) {
            String message = String.format(
                    "Impossible de supprimer la région '%s'. Elle est utilisée par : %s. " +
                            "Veuillez d'abord réassigner ou supprimer ces éléments.",
                    region.getNom(),
                    String.join(", ", dependances));
            throw new IllegalStateException(message);
        }

        repository.delete(region);
    }

    @Override
    public byte[] exporterRegionsEnExcel() {
        List<Region> regions = repository.findAll();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Regions");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("nom");
            headerRow.createCell(1).setCellValue("code");

            int rowIndex = 1;
            for (Region region : regions) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(safeString(region.getNom()));
                row.createCell(1).setCellValue(safeString(region.getCode()));
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'exporter les régions vers Excel", e);
        }
    }

    @Override
    @Transactional
    public RegionImportResponse importerRegionsDepuisExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier Excel est requis");
        }

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException("Le fichier Excel ne contient pas de feuille valide");
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Le fichier Excel ne contient pas d'en-tête");
            }

            Map<String, Integer> headers = new HashMap<>();
            for (int i = 0; i <= headerRow.getLastCellNum(); i++) {
                String headerName = getCellValueAsString(headerRow.getCell(i));
                if (headerName != null && !headerName.isBlank()) {
                    headers.put(headerName.trim().toLowerCase(), i);
                }
            }

            if (!headers.containsKey("nom")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'nom'");
            }
            if (!headers.containsKey("code")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'code'");
            }

            int createdCount = 0;
            int updatedCount = 0;
            int skippedCount = 0;
            List<String> errors = new ArrayList<>();

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                String nom = getCellValueAsString(row.getCell(headers.get("nom")));
                String code = getCellValueAsString(row.getCell(headers.get("code")));

                if (nom == null || nom.isBlank()) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : le nom est obligatoire");
                    continue;
                }

                if (code == null || code.isBlank()) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : le code est obligatoire");
                    continue;
                }

                Region existingRegion = repository.findByNom(nom.trim()).orElse(null);
                if (existingRegion == null) {
                    existingRegion = repository.findByCode(code.trim()).orElse(null);
                }

                if (existingRegion != null) {
                    boolean changed = false;
                    if (!Objects.equals(existingRegion.getNom(), nom.trim())) {
                        existingRegion.setNom(nom.trim());
                        changed = true;
                    }

                    String normalizedCode = (code == null || code.isBlank()) ? null : code.trim();
                    if (!Objects.equals(existingRegion.getCode(), normalizedCode)) {
                        existingRegion.setCode(normalizedCode);
                        changed = true;
                    }

                    if (changed) {
                        repository.save(existingRegion);
                        updatedCount++;
                    } else {
                        skippedCount++;
                    }
                } else {
                    Region newRegion = new Region();
                    newRegion.setNom(nom.trim());
                    newRegion.setCode((code == null || code.isBlank()) ? null : code.trim());
                    repository.save(newRegion);
                    createdCount++;
                }
            }

            String message = String.format(
                    "Import terminé : %d créé(s), %d mis à jour, %d ignoré(s)",
                    createdCount,
                    updatedCount,
                    skippedCount);
            return new RegionImportResponse(true, message, createdCount, updatedCount, skippedCount, errors);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'importer les régions depuis Excel", e);
        }
    }

    // --- Helpers ---
    private Region getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Région introuvable avec l'ID: " + id));
    }

    private RegionResponse mapToResponse(Region region) {
        RegionResponse response = new RegionResponse();
        response.setId(region.getId());
        response.setNom(region.getNom());
        response.setCode(region.getCode());
        response.setCreatedAt(region.getCreatedAt());
        response.setUpdatedAt(region.getUpdatedAt());
        return response;
    }

    private String safeString(String value) {
        return value == null ? "" : value;
    }

    private String getCellValueAsString(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) {
            return null;
        }

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}
