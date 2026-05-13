package com.example.gestionmutuelles.Mutuelle.DemandeAgrement.Exception;

/**
 * Exception levée lors de validations de création de demande d'agrément
 * Contient la raison de l'échec pour une meilleure gestion dans le controller
 */
public class ValidationDemandeAgrementException extends RuntimeException {

    private final String raison;

    public enum Raison {
        MUTUELLE_ALREADY_AGREED("est_agree"),
        DEMANDE_ALREADY_SUBMITTED("demande_existante");

        private final String code;

        Raison(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }

    public ValidationDemandeAgrementException(String message, Raison raison) {
        super(message);
        this.raison = raison.getCode();
    }

    public String getRaison() {
        return raison;
    }
}
