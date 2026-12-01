package Model;

public enum Statut {
    A_FAIRE("A_FAIRE"),
    EN_COURS("EN_COURS"),
    EN_REVUE("EN_REVUE"),
    TERMINEE("TERMINEE");

    private final String libelle;

    Statut(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
