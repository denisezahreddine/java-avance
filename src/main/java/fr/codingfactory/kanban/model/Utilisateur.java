package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

public record Utilisateur(Long id, String nom, String email) implements Identifiable<Long> {

    /** Constructeur compact : validation des données. */
    public Utilisateur {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur est obligatoire");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide : " + email);
        }
    }

    // Le record génère id() : il faut aussi fournir getId()
    @Override
    public Long getId() {
        return id;
    }
}
