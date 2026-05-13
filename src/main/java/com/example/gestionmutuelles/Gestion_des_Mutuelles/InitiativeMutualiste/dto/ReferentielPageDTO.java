package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto;

import org.springframework.data.domain.Page;

public class ReferentielPageDTO {
    private Page<ReferentielItemDTO> content;
    private ReferentielStatsDTO stats;

    public ReferentielPageDTO() {
    }

    public ReferentielPageDTO(Page<ReferentielItemDTO> content, ReferentielStatsDTO stats) {
        this.content = content;
        this.stats = stats;
    }

    public Page<ReferentielItemDTO> getContent() {
        return content;
    }

    public void setContent(Page<ReferentielItemDTO> content) {
        this.content = content;
    }

    public ReferentielStatsDTO getStats() {
        return stats;
    }

    public void setStats(ReferentielStatsDTO stats) {
        this.stats = stats;
    }
}
