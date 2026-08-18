package com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto;

import java.util.ArrayList;
import java.util.List;

public class ProvinceImportResponse {

    private boolean success;
    private String message;
    private int createdCount;
    private int updatedCount;
    private int skippedCount;
    private List<String> errors = new ArrayList<>();

    public ProvinceImportResponse() {
    }

    public ProvinceImportResponse(boolean success, String message, int createdCount, int updatedCount,
            int skippedCount, List<String> errors) {
        this.success = success;
        this.message = message;
        this.createdCount = createdCount;
        this.updatedCount = updatedCount;
        this.skippedCount = skippedCount;
        this.errors = errors != null ? errors : new ArrayList<>();
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getCreatedCount() {
        return createdCount;
    }

    public void setCreatedCount(int createdCount) {
        this.createdCount = createdCount;
    }

    public int getUpdatedCount() {
        return updatedCount;
    }

    public void setUpdatedCount(int updatedCount) {
        this.updatedCount = updatedCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors != null ? errors : new ArrayList<>();
    }
}
