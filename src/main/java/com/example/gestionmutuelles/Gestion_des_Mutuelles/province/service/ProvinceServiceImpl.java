package com.example.gestionmutuelles.Gestion_des_Mutuelles.province.service;

import com.example.gestionmutuelles.Entity.Province;
import com.example.gestionmutuelles.Entity.Region;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceImportResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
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
public class ProvinceServiceImpl implements ProvinceService {

    private final ProvinceRepository repository;
    private final RegionRepository regionRepository;
    private final CommuneRepository communeRepository;
    private final MutuelleRepository mutuelleRepository;

    public ProvinceServiceImpl(ProvinceRepository repository,
            RegionRepository regionRepository,
            CommuneRepository communeRepository,
            MutuelleRepository mutuelleRepository) {
        this.repository = repository;
        this.regionRepository = regionRepository;
        this.communeRepository = communeRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    @Override
    @Transactional
    public ProvinceResponse creerProvince(ProvinceCreateRequest request) {
        if (repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une province avec le nom " + request.getNom() + " existe dejà");
        }

        Province province = new Province();
        province.setNom(request.getNom());
        province.setCode(request.getCode());

        if (request.getRegionId() != null) {
            Region region = regionRepository.findById(request.getRegionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Region introuvable avec l'ID: " + request.getRegionId()));
            province.setRegion(region);
        }

        Province saved = repository.save(province);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public ProvinceResponse modifierProvince(UUID id, ProvinceUpdateRequest request) {
        Province province = getEntity(id);

        if (!province.getNom().equals(request.getNom()) && repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une province avec le nom " + request.getNom() + " existe dejà");
        }

        province.setNom(request.getNom());
        province.setCode(request.getCode());

        if (request.getRegionId() != null) {
            Region region = regionRepository.findById(request.getRegionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Region introuvable avec l'ID: " + request.getRegionId()));
            province.setRegion(region);
        } else {
            province.setRegion(null);
        }

        return mapToResponse(province);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public ProvinceResponse getProvince(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public List<ProvinceResponse> listerProvinces() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void supprimerProvince(UUID id) {
        Province province = getEntity(id);

        List<String> dependances = new ArrayList<>();

        long nombreCommunes = communeRepository.countByProvinceId(id);
        if (nombreCommunes > 0) {
            dependances.add(nombreCommunes + " commune(s)");
        }

        long nombreMutuelles = mutuelleRepository.countByProvinceId(id);
        if (nombreMutuelles > 0) {
            dependances.add(nombreMutuelles + " mutuelle(s)");
        }

        if (!dependances.isEmpty()) {
            String message = String.format(
                    "Impossible de supprimer la province '%s'. Elle est utilisee par : %s. " +
                            "Veuillez d'abord reassigner ou supprimer ces elements.",
                    province.getNom(),
                    String.join(", ", dependances));
            throw new IllegalStateException(message);
        }

        repository.delete(province);
    }

    // ── Export Excel ──────────────────────────────────────────────────────────

    @Override
    public byte[] exporterProvincesEnExcel() {
        List<Province> provinces = repository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Provinces");

            // En-tete
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("nom");
            headerRow.createCell(1).setCellValue("code");
            headerRow.createCell(2).setCellValue("region_code");

            // Donnees
            int rowIndex = 1;
            for (Province province : provinces) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(safeString(province.getNom()));
                row.createCell(1).setCellValue(safeString(province.getCode()));
                row.createCell(2).setCellValue(
                        province.getRegion() != null ? safeString(province.getRegion().getCode()) : "");
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);

            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'exporter les provinces vers Excel", e);
        }
    }

    // ── Import Excel ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProvinceImportResponse importerProvincesDepuisExcel(MultipartFile file) {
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
                throw new IllegalArgumentException("Le fichier Excel ne contient pas d'en-tete");
            }

            // Lecture des en-tetes
            Map<String, Integer> headers = new HashMap<>();
            for (int i = 0; i <= headerRow.getLastCellNum(); i++) {
                String headerName = getCellValueAsString(headerRow.getCell(i));
                if (headerName != null && !headerName.isBlank()) {
                    headers.put(headerName.trim().toLowerCase(), i);
                }
            }

            // Verification colonnes obligatoires
            if (!headers.containsKey("nom")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'nom'");
            }
            if (!headers.containsKey("code")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'code'");
            }
            if (!headers.containsKey("region_code")) {
                throw new IllegalArgumentException("Le fichier doit contenir une colonne 'region_code'");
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
                String regionCode = getCellValueAsString(row.getCell(headers.get("region_code")));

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

                // Validation : region_code obligatoire
                if (regionCode == null || regionCode.isBlank()) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : le code region (region_code) est obligatoire");
                    continue;
                }

                // Resolution de la region par son code
                Region region = regionRepository.findByCode(regionCode.trim()).orElse(null);
                if (region == null) {
                    skippedCount++;
                    errors.add("Ligne " + (rowIndex + 1) + " : region introuvable avec le code '"
                            + regionCode.trim() + "'");
                    continue;
                }

                // Upsert : chercher province existante par nom, puis par code
                Province existingProvince = repository.findByNom(nom.trim()).orElse(null);
                if (existingProvince == null) {
                    existingProvince = repository.findByCode(code.trim()).orElse(null);
                }

                if (existingProvince != null) {
                    // Mise a jour
                    boolean changed = false;

                    if (!Objects.equals(existingProvince.getNom(), nom.trim())) {
                        existingProvince.setNom(nom.trim());
                        changed = true;
                    }

                    String normalizedCode = code.trim();
                    if (!Objects.equals(existingProvince.getCode(), normalizedCode)) {
                        existingProvince.setCode(normalizedCode);
                        changed = true;
                    }

                    UUID existingRegionId = existingProvince.getRegion() != null
                            ? existingProvince.getRegion().getId()
                            : null;
                    if (!Objects.equals(existingRegionId, region.getId())) {
                        existingProvince.setRegion(region);
                        changed = true;
                    }

                    if (changed) {
                        repository.save(existingProvince);
                        updatedCount++;
                    } else {
                        skippedCount++;
                    }
                } else {
                    // Creation
                    Province newProvince = new Province();
                    newProvince.setNom(nom.trim());
                    newProvince.setCode((code == null || code.isBlank()) ? null : code.trim());
                    newProvince.setRegion(region);
                    repository.save(newProvince);
                    createdCount++;
                }
            }

            String message = String.format(
                    "Import termine : %d creee(s), %d mise(s) a jour, %d ignoree(s)",
                    createdCount, updatedCount, skippedCount);
            return new ProvinceImportResponse(true, message, createdCount, updatedCount, skippedCount, errors);

        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'importer les provinces depuis Excel", e);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Province getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Province introuvable avec l'ID: " + id));
    }

    private ProvinceResponse mapToResponse(Province province) {
        ProvinceResponse response = new ProvinceResponse();
        response.setId(province.getId());
        response.setNom(province.getNom());
        response.setCode(province.getCode());
        response.setCreatedAt(province.getCreatedAt());
        response.setUpdatedAt(province.getUpdatedAt());

        if (province.getRegion() != null) {
            ProvinceResponse.RegionDTO regionDTO = new ProvinceResponse.RegionDTO();
            regionDTO.setId(province.getRegion().getId());
            regionDTO.setNom(province.getRegion().getNom());
            response.setRegion(regionDTO);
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
