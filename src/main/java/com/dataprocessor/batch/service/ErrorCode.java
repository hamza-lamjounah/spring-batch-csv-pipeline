package com.dataprocessor.batch.service;

public enum ErrorCode {

    VALUE_TOO_LONG("La valeur d\u00e9passe 100 caract\u00e8res"),
    DATABASE_UNAVAILABLE("Base de donn\u00e9es inaccessible"),
    DATA_INTEGRITY_ERROR("Violation d\u00e9quit\u00e9 des donn\u00e9es"),
    TRANSACTION_ERROR("Erreur de transaction"),
    DATABASE_ERROR("Erreur technique base de donn\u00e9es"),
    UNKNOWN_ERROR("Erreur inattendue"),
    FORMAT_LIGNE_INCORRECTE("Format de ligne incorrect"),
    FORMAT_FICHIER_INCORRECTE("Format de fichier incorrect");

    private final String message;

    ErrorCode(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
