package Model;

import Repository.Identifiable;

public record Utilisateur() implements Identifiable<Long> {
    private static Long id;
    private static String nom;
    private static String email;

    @Override
    public Long getId() {
        return 0L;
    }

    public Utilisateur {
        if (nom.isEmpty() && !email.contains("@")){
            throw new IllegalArgumentException("Le nom est vide et l'eamil n'est pas valide");
        }
    }

    public static String nom() {
        return nom;
    }

    public static String email() {
        return email;
    }


}
