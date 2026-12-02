package Model;

import Repository.Identifiable;

import java.util.Objects;

public record Utilisateur(Long id, String nom, String email) implements Identifiable<Long> {
    @Override
    public Long getId() {
        return id;
    }

    public Utilisateur {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être nul.");
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("L'adresse e-mail n'est pas valide.");
        }
    }
}
