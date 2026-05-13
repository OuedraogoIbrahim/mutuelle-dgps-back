package com.example.gestionmutuelles.Mutuelle.Comptabilite.Service;

import com.example.gestionmutuelles.Enum.SensOperation;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.JournalResponse;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.NatureOperationDTO;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.OperationDTO;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.OperationRequest;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.NatureOperationUpdateRequest;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO.StatistiquesComptabiliteDTO;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.NatureOperation;
import com.example.gestionmutuelles.Entity.Operation;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.Repository.NatureOperationRepository;
import com.example.gestionmutuelles.Mutuelle.Comptabilite.Repository.OperationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour la gestion de la comptabilité (opérations et natures)
 */
@Service
@Transactional
public class ComptabiliteService {

    private final OperationRepository operationRepository;
    private final NatureOperationRepository natureOperationRepository;
    private final MutuelleRepository mutuelleRepository;

    public ComptabiliteService(OperationRepository operationRepository,
            NatureOperationRepository natureOperationRepository,
            MutuelleRepository mutuelleRepository) {
        this.operationRepository = operationRepository;
        this.natureOperationRepository = natureOperationRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    /**
     * Créer une nouvelle opération
     * Le sens est automatiquement déterminé par la nature
     * Le code comptable est auto-généré
     */
    public OperationDTO creerOperation(UUID mutuelleId, OperationRequest request) {
        // Récupérer la nature d'opération
        NatureOperation nature = natureOperationRepository.findById(request.getNatureId())
                .orElseThrow(() -> new IllegalArgumentException("Nature d'opération non trouvée"));

        // Vérifier que la nature est active
        if (!nature.getEstActif()) {
            throw new IllegalStateException("Cette nature d'opération n'est plus active");
        }

        // Créer l'opération
        Operation operation = new Operation();
        operation.setMutuelleId(mutuelleId);
        operation.setDateOperation(request.getDateOperation());
        operation.setLibelle(request.getLibelle());
        operation.setNature(nature);
        operation.setMontant(request.getMontant());
        operation.setSens(nature.getSens()); // Le sens est déterminé par la nature
        operation.setReferenceExterne(request.getReferenceExterne());
        operation.setDescription(request.getDescription());

        // Générer le code comptable
        operation.setCodeComptable(genererCodeComptable(mutuelleId, request.getDateOperation()));

        // Sauvegarder
        Operation savedOperation = operationRepository.save(operation);

        return mapToDTO(savedOperation);
    }

    /**
     * Générer un code comptable unique
     * Format: OP-YYYYMMDD-{numero}
     */
    private String genererCodeComptable(UUID mutuelleId, LocalDate dateOperation) {
        String datePrefix = dateOperation.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String baseCode = "OP-" + datePrefix;

        // Compter combien d'opérations existent avec ce préfixe pour cette mutuelle
        int compteur = 1;
        String codeComptable;

        do {
            codeComptable = String.format("%s-%03d", baseCode, compteur);
            compteur++;
        } while (operationRepository.existsByCodeComptable(codeComptable));

        return codeComptable;
    }

    /**
     * * Récupérer les opérations d'une mutuelle avec pagination et filtres
     * optionnels
     */
    public Page<OperationDTO> listerOperationsAvecFiltres(UUID mutuelleId, LocalDate dateDebut,
            LocalDate dateFin, SensOperation sens, String libelle, Pageable pageable) {
        return operationRepository.findWithFilters(mutuelleId, dateDebut, dateFin, sens, libelle, pageable)
                .map(this::mapToDTO);
    }

    /**
     * * Récupérer toutes les opérations d'une mutuelle avec pagination
     */
    public Page<OperationDTO> listerOperations(UUID mutuelleId, Pageable pageable) {
        return operationRepository.findByMutuelleIdOrderByDateOperationDesc(mutuelleId, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Récupérer les opérations d'une mutuelle entre deux dates
     */
    public List<OperationDTO> listerOperationsEntreDates(UUID mutuelleId, LocalDate dateDebut, LocalDate dateFin) {
        return operationRepository.findByMutuelleIdAndDateOperationBetweenOrderByDateOperationDesc(
                mutuelleId, dateDebut, dateFin)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les opérations d'un sens particulier (RECETTE ou DEPENSE)
     */
    public List<OperationDTO> listerOperationsParSens(UUID mutuelleId, SensOperation sens) {
        return operationRepository.findByMutuelleIdAndSensOrderByDateOperationDesc(mutuelleId, sens)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les opérations d'une nature particulière
     */
    public List<OperationDTO> listerOperationsParNature(UUID mutuelleId, Long natureId) {
        return operationRepository.findByMutuelleIdAndNatureIdOrderByDateOperationDesc(mutuelleId, natureId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer une opération par son ID
     */
    public OperationDTO obtenirOperation(UUID operationId) {
        Operation operation = operationRepository.findById(operationId)
                .orElseThrow(() -> new IllegalArgumentException("Opération non trouvée"));
        return mapToDTO(operation);
    }

    /**
     * Obtenir le journal complet avec totaux
     */
    public JournalResponse obtenirJournal(UUID mutuelleId) {
        List<OperationDTO> operations = operationRepository.findByMutuelleIdOrderByDateOperationDesc(mutuelleId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        BigDecimal totalRecettes = operationRepository.calculateTotalRecettes(mutuelleId);
        BigDecimal totalDepenses = operationRepository.calculateTotalDepenses(mutuelleId);

        // Calculer le solde (recettes - dépenses)
        BigDecimal solde = totalRecettes.subtract(totalDepenses);

        return new JournalResponse(operations, totalRecettes, totalDepenses, solde);
    }

    /**
     * Obtenir le journal entre deux dates
     */
    public JournalResponse obtenirJournalEntreDates(UUID mutuelleId, LocalDate dateDebut, LocalDate dateFin) {
        List<OperationDTO> operations = listerOperationsEntreDates(mutuelleId, dateDebut, dateFin);

        BigDecimal totalRecettes = operationRepository.calculateTotalRecettesBetween(mutuelleId, dateDebut, dateFin);
        BigDecimal totalDepenses = operationRepository.calculateTotalDepensesBetween(mutuelleId, dateDebut, dateFin);

        BigDecimal solde = totalRecettes.subtract(totalDepenses);

        return new JournalResponse(operations, totalRecettes, totalDepenses, solde);
    }

    /**
     * Récupérer TOUTES les natures d'une mutuelle (actives et inactives)
     */
    public List<NatureOperationDTO> listerToutesNatures(UUID mutuelleId) {
        return natureOperationRepository.findByMutuelleId(mutuelleId)
                .stream()
                .map(this::mapNatureToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer toutes les natures actives d'une mutuelle
     */
    public List<NatureOperationDTO> listerNaturesActives(UUID mutuelleId) {
        return natureOperationRepository.findByMutuelleIdAndEstActifTrue(mutuelleId)
                .stream()
                .map(this::mapNatureToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les natures d'un sens particulier d'une mutuelle
     */
    public List<NatureOperationDTO> listerNaturesParSens(UUID mutuelleId, SensOperation sens) {
        return natureOperationRepository.findByMutuelleIdAndSensAndEstActifTrue(mutuelleId, sens)
                .stream()
                .map(this::mapNatureToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer une nature par son ID
     */
    public NatureOperationDTO obtenirNature(Long natureId) {
        NatureOperation nature = natureOperationRepository.findById(natureId)
                .orElseThrow(() -> new IllegalArgumentException("Nature d'opération non trouvée"));
        return mapNatureToDTO(nature);
    }

    /**
     * Créer une nouvelle nature d'opération
     */
    public NatureOperationDTO creerNature(UUID mutuelleId, String code, String intitule, SensOperation sens) {
        // Récupérer la mutuelle
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new IllegalArgumentException("Mutuelle non trouvée"));

        // Vérifier que le code n'existe pas déjà pour cette mutuelle
        if (natureOperationRepository.existsByMutuelleIdAndCode(mutuelleId, code)) {
            throw new IllegalArgumentException("Un code avec cette valeur existe déjà pour cette mutuelle");
        }

        NatureOperation nature = new NatureOperation(mutuelle, code, intitule, sens);
        NatureOperation saved = natureOperationRepository.save(nature);

        return mapNatureToDTO(saved);
    }

    /**
     * Modifier une nature d'opération (intitule et description)
     */
    public NatureOperationDTO modifierNature(Long natureId, NatureOperationUpdateRequest request) {
        NatureOperation nature = natureOperationRepository.findById(natureId)
                .orElseThrow(() -> new IllegalArgumentException("Nature d'opération non trouvée"));

        nature.setIntitule(request.getIntitule());
        nature.setDescription(request.getDescription());
        NatureOperation updated = natureOperationRepository.save(nature);

        return mapNatureToDTO(updated);
    }

    /**
     * Désactiver une nature d'opération
     */
    public NatureOperationDTO desactiverNature(Long natureId) {
        NatureOperation nature = natureOperationRepository.findById(natureId)
                .orElseThrow(() -> new IllegalArgumentException("Nature d'opération non trouvée"));

        nature.setEstActif(false);
        NatureOperation updated = natureOperationRepository.save(nature);

        return mapNatureToDTO(updated);
    }

    /**
     * Basculer le statut d'une nature (estActif: true <-> false)
     */
    public NatureOperationDTO toggleNature(Long natureId) {
        NatureOperation nature = natureOperationRepository.findById(natureId)
                .orElseThrow(() -> new IllegalArgumentException("Nature d'opération non trouvée"));

        nature.setEstActif(!nature.getEstActif());
        NatureOperation updated = natureOperationRepository.save(nature);

        return mapNatureToDTO(updated);
    }

    /**
     * Mapper Operation vers OperationDTO
     */
    private OperationDTO mapToDTO(Operation operation) {
        OperationDTO dto = new OperationDTO();
        dto.setId(operation.getId());
        dto.setMutuelleId(operation.getMutuelleId());
        dto.setDateOperation(operation.getDateOperation());
        dto.setLibelle(operation.getLibelle());
        dto.setNature(mapNatureToDTO(operation.getNature()));
        dto.setMontant(operation.getMontant());
        dto.setSens(operation.getSens());
        dto.setCodeComptable(operation.getCodeComptable());
        dto.setReferenceExterne(operation.getReferenceExterne());
        dto.setDescription(operation.getDescription());
        dto.setCreatedAt(operation.getCreatedAt());
        dto.setUpdatedAt(operation.getUpdatedAt());
        return dto;
    }

    /**
     * Mapper NatureOperation vers NatureOperationDTO
     */
    private NatureOperationDTO mapNatureToDTO(NatureOperation nature) {
        if (nature == null) {
            return null;
        }
        NatureOperationDTO dto = new NatureOperationDTO();
        dto.setId(nature.getId());
        dto.setMutuelleId(nature.getMutuelleId());
        dto.setCode(nature.getCode());
        dto.setIntitule(nature.getIntitule());
        dto.setSens(nature.getSens());
        dto.setDescription(nature.getDescription());
        dto.setEstActif(nature.getEstActif());
        return dto;
    }

    /**
     * Obtenir les statistiques comptables (totaux, solde, comptages)
     */
    public StatistiquesComptabiliteDTO obtenirStatistiques(UUID mutuelleId) {
        // Récupérer toutes les opérations de la mutuelle
        List<Operation> operations = operationRepository.findByMutuelleIdOrderByDateOperationDesc(mutuelleId);

        // Calculer les totaux
        BigDecimal totalRecettes = operations.stream()
                .filter(op -> SensOperation.RECETTE.equals(op.getSens()))
                .map(Operation::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDepenses = operations.stream()
                .filter(op -> SensOperation.DEPENSE.equals(op.getSens()))
                .map(Operation::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal solde = totalRecettes.subtract(totalDepenses);

        // Compter les opérations
        long nombreTotal = operations.size();
        long nombreRecettes = operations.stream()
                .filter(op -> SensOperation.RECETTE.equals(op.getSens()))
                .count();
        long nombreDepenses = operations.stream()
                .filter(op -> SensOperation.DEPENSE.equals(op.getSens()))
                .count();

        return new StatistiquesComptabiliteDTO(
                totalRecettes,
                totalDepenses,
                solde,
                nombreTotal,
                nombreRecettes,
                nombreDepenses);
    }

    /**
     * Exporter les opérations en fichier Excel
     * 
     * @param mutuelleId ID de la mutuelle
     * @param sensFilter Type d'opération à exporter (null pour tous)
     * @param dateDebut  Date de début optionnelle
     * @param dateFin    Date de fin optionnelle
     * @return Bytes du fichier Excel
     */
    public byte[] exporterOperationsEnExcel(UUID mutuelleId, SensOperation sensFilter, LocalDate dateDebut,
            LocalDate dateFin) throws IOException {
        // Récupérer les opérations
        List<Operation> operations = operationRepository.findByMutuelleIdOrderByDateOperationDesc(mutuelleId);

        // Filtrer par sens si spécifié
        if (sensFilter != null) {
            operations = operations.stream()
                    .filter(op -> sensFilter.equals(op.getSens()))
                    .collect(Collectors.toList());
        }

        // Filtrer par dates si spécifiées
        if (dateDebut != null) {
            operations = operations.stream()
                    .filter(op -> !op.getDateOperation().isBefore(dateDebut))
                    .collect(Collectors.toList());
        }

        if (dateFin != null) {
            operations = operations.stream()
                    .filter(op -> !op.getDateOperation().isAfter(dateFin))
                    .collect(Collectors.toList());
        }

        // Créer le workbook Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Opérations");

        // Créer le style pour l'en-tête
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);

        // Créer la ligne d'en-tête
        Row headerRow = sheet.createRow(0);
        String[] headers = { "Date", "Libellé", "Nature d'Opération", "Type", "Montant" };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Ajouter les données
        int rowNum = 1;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Créer le style pour les montants (format numérique standard)
        CellStyle montantStyle = workbook.createCellStyle();
        montantStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));

        for (Operation operation : operations) {
            Row row = sheet.createRow(rowNum++);

            // Date
            row.createCell(0).setCellValue(operation.getDateOperation().format(formatter));

            // Libellé
            row.createCell(1).setCellValue(operation.getLibelle() != null ? operation.getLibelle() : "");

            // Nature d'opération
            String natureIntitule = operation.getNature() != null ? operation.getNature().getIntitule() : "";
            row.createCell(2).setCellValue(natureIntitule);

            // Type (RECETTE ou DEPENSE)
            row.createCell(3).setCellValue(operation.getSens().name());

            // Montant - Format numérique
            Cell montantCell = row.createCell(4);
            if (operation.getMontant() != null) {
                montantCell.setCellValue(operation.getMontant().doubleValue());
                montantCell.setCellStyle(montantStyle);
            } else {
                montantCell.setCellValue(0.0);
                montantCell.setCellStyle(montantStyle);
            }
        }

        // Ajuster la largeur des colonnes
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);
        sheet.autoSizeColumn(4);

        // Augmenter la largeur de toutes les colonnes pour meilleure lisibilité
        sheet.setColumnWidth(0, 4000); // Date
        sheet.setColumnWidth(1, 6000); // Libellé
        sheet.setColumnWidth(2, 6000); // Nature d'Opération
        sheet.setColumnWidth(3, 4000); // Type
        sheet.setColumnWidth(4, 5000); // Montant

        // Convertir en bytes
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }
}
