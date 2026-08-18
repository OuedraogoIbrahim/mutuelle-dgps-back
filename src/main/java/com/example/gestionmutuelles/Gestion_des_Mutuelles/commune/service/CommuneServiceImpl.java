package com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.service;

import com.example.gestionmutuelles.Entity.Commune;
import com.example.gestionmutuelles.Entity.Province;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneImportResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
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
public class CommuneServiceImpl implements CommuneService {

    private final CommuneRepository repository;
    private final ProvinceRepository provinceRepository;
    private final MutuelleRepository mutuelleRepository;

    public CommuneServiceImpl(CommuneRepository repository,
            ProvinceRepository provinceRepository,
            MutuelleRepository mutuelleRepository) {
        this.repository = repository;
        this.provinceRepository = provinceRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    @Override
    @Transactional
    public CommuneResponse creerCommune(CommuneCreateRequest request) {
        if (repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une commune avec le nom " + request.getNom() + " existe déjà");
        }

        Commune commune = new Commune();
        commune.setNom(request.getNom());
        commune.setCode(request.getCode());

        // Lier à la province si fournie
        if (request.getProvinceId() != null) {
            Province province = provinceRepository.findById(request.getProvinceId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Province introuvable avec l'ID: " + request.getProvinceId()));
            commune.setProvince(province);
        }

        Commune saved = repository.save(commune);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public CommuneResponse modifierCommune(UUID id, CommuneUpdateRequest request) {
        Commune commune = getEntity(id);

        if (!commune.getNom().equals(request.getNom()) && repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une commune avec le nom " + request.getNom() + " existe déjà");
        }

        commune.setNom(request.getNom());
        commune.setCode(request.getCode());

        // Mettre à jour la province
        if (request.getProvinceId() != null) {
            Province province = provinceRepository.findById(request.getProvinceId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Province introuvable avec l'ID: " + request.getProvinceId()));
            commune.setProvince(province);
        } else {
            commune.setProvince(null);
        }

        return mapToResponse(commune);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public CommuneResponse getCommune(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public Page<CommuneResponse> listerCommunes(Pageable pageable) {
        // Ajouter le tri par nom (alphabétique) au pageable existant
        Pageable pageableWithSort = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Order.asc("nom")));
        return repository.findAll(pageableWithSort).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void supprimerCommune(UUID id) {
        Commune commune = getEntity(id);

        // Vérifier les dépendances avant suppression
        long nombreMutuelles = mutuelleRepository.countByCommuneId(id);

        if (nombreMutuelles > 0) {
            String message = String.format(
                    "Impossible de supprimer la commune '%s'. Elle est utilisée par %d mutuelle(s). " +
                            "Veuillez d'abord réassigner ces mutuelles à une autre commune.",
                    commune.getNom(),
                    nombreMutuelles);
            throw new IllegalStateException(message);
        }

        repository.delete(commune);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public List<CommuneResponse> listerToutesCommunes() {
        return repository.findAll().stream()
                .sorted((c1, c2) -> c1.getNom().compareToIgnoreCase(c2.getNom()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── Export Excel ──────────────────────────────────────────────────────────

    @Override
    public byte[] exporterCommunesEnExcel() {
        List<Commune> communes = repository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Communes");

            // En-tête
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("nom");
            headerRow.createCell(1).setCellValue("code");
            headerRow.createCell(2).setCellValue("province_code");

            // Données
            int rowIndex = 1;
            for (Commune commune : communes) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(safeString(commune.getNom()));
                row.createCell(1).setCellValue(safeString(commune.getCode()));
                row.createCell(2).setCellValue(
                        commune.getProvince() != null ? safeString(commune.getProvince().getCode()) : "");
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);

            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'exporter les communes vers Excel", e);
        }
    }

    // ── Import Excel ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CommuneImportResponse importerCommunesDepuisExcel(MultipartFile file) {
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

            // Lecture des en-têtes
            Map<String, Integer> headers = new HashMap<>();
            for (int i = 0; i <= headerRow.getLastCellNum(); i++) {
                String headerName = getCellValueAsString(headerRow.getCell(i));
                if (headerName != null && !headerName.isBlank()) {
                    headers.put(headerName.trim().toLowerCase(), i);
                }
            }

            // Vérification colonnes obligatoires
            if (!headers.containsKey("nom")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'nom'");
            }
            if (!headers.containsKey("code")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'code'");
            }
            if (!headers.containsKey("province_code")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'province_code'");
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
                String provinceCode = getCellValueAsString(row.getCell(headers.get("province_code")));

                // Validation : nom obligatoire
                if (nom == null || nom.isBlank()) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : le nom est obligatoire");
                    continue;
                }

                // Validation : code obligatoire
                if (code == null || code.isBlank()) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : le code est obligatoire");
                    continue;
                }

                // Validation : province_code obligatoire
                if (provinceCode == null || provinceCode.isBlank()) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : le code de la province (province_code) est obligatoire");
                    continue;
                }

                // Résolution de la province par son code
                Province province = provinceRepository.findByCode(provinceCode.trim()).orElse(null);
                if (province == null) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : province introuvable avec le code '"
                            + provinceCode.trim() + "'");
                    continue;
                }

                // Upsert : chercher commune existante par nom, puis par code
                Commune existingCommune = repository.findByNom(nom.trim()).orElse(null);
                if (existingCommune == null) {
                    existingCommune = repository.findByCode(code.trim()).orElse(null);
                }

                if (existingCommune != null) {
                    // Mise à jour
                    boolean changed = false;

                    if (!Objects.equals(existingCommune.getNom(), nom.trim())) {
                        existingCommune.setNom(nom.trim());
                        changed = true;
                    }

                    String normalizedCode = code.trim();
                    if (!Objects.equals(existingCommune.getCode(), normalizedCode)) {
                        existingCommune.setCode(normalizedCode);
                        changed = true;
                    }

                    UUID existingProvinceId = existingCommune.getProvince() != null
                            ? existingCommune.getProvince().getId()
                            : null;
                    if (!Objects.equals(existingProvinceId, province.getId())) {
                        existingCommune.setProvince(province);
                        changed = true;
                    }

                    if (changed) {
                        repository.save(existingCommune);
                        updatedCount++;
                    } else {
                        skippedCount++;
                    }
                } else {
                    // Création
                    Commune newCommune = new Commune();
                    newCommune.setNom(nom.trim());
                    newCommune.setCode((code == null || code.isBlank()) ? null : code.trim());
                    newCommune.setProvince(province);
                    repository.save(newCommune);
                    createdCount++;
                }
            }

            String message = String.format(
                    "Import terminé : %d commune(s) créée(s), %d mise(s) à jour, %d ignorée(s)",
                    createdCount, updatedCount, skippedCount);
            return new CommuneImportResponse(true, message, createdCount, updatedCount, skippedCount, errors);

        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'importer les communes depuis Excel", e);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Commune getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Commune introuvable avec l'ID: " + id));
    }

    private CommuneResponse mapToResponse(Commune commune) {
        CommuneResponse response = new CommuneResponse();
        response.setId(commune.getId());
        response.setNom(commune.getNom());
        response.setCode(commune.getCode());
        response.setCreatedAt(commune.getCreatedAt());
        response.setUpdatedAt(commune.getUpdatedAt());

        // Mapper la province si elle existe
        if (commune.getProvince() != null) {
            CommuneResponse.ProvinceDTO provinceDTO = new CommuneResponse.ProvinceDTO();
            provinceDTO.setId(commune.getProvince().getId());
            provinceDTO.setNom(commune.getProvince().getNom());
            response.setProvince(provinceDTO);
        }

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
