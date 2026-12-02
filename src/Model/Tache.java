package Model;

import Exception.TransitionInvalideException;
import Repository.Identifiable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Tache implements Identifiable<Long>, Comparable<Tache> {
    private final Long id;
    private final String titre;
    private final String description;
    private Statut statut = Statut.A_FAIRE;
    private Priorite priorite;
    private final LocalDate echeance;
    private Utilisateur assigne;
    private final Set<String> etiquettes;

    public Tache(Long id, String titre, Priorite priorite) {
        this(id, titre, null, priorite, null, null, Set.of());
    }

    public Tache(Long id, String titre, String description, Priorite priorite,
                 LocalDate echeance, Utilisateur assigne, Set<String> etiquettes) {
        this.id = id;
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire.");
        }
        this.titre = titre;
        this.description = description;
        this.priorite = Objects.requireNonNull(priorite, "La priorité est obligatoire.");
        this.echeance = echeance;
        this.assigne = assigne;
        this.etiquettes = new LinkedHashSet<>(
                Objects.requireNonNull(etiquettes, "Les étiquettes ne peuvent pas être nulles."));
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public Statut getStatut() {
        return statut;
    }

    public void changerStatut(Statut statut) {
        Objects.requireNonNull(statut, "Le statut ne peut pas être nul.");
        if ((this.statut == Statut.TERMINEE && statut == Statut.A_FAIRE)
                || (this.statut == Statut.A_FAIRE && statut == Statut.TERMINEE)) {
            throw new TransitionInvalideException(
                    "Transition de " + this.statut + " vers " + statut + " interdite.");
        }
        this.statut = statut;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = Objects.requireNonNull(priorite, "La priorité ne peut pas être nulle.");
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public Utilisateur getAssigne() {
        return assigne;
    }

    public void assigner(Utilisateur assigne) {
        this.assigne = assigne;
    }

    public Set<String> getEtiquettes() {
        return Collections.unmodifiableSet(etiquettes);
    }

    public void ajouterEtiquette(String etiquette) {
        etiquettes.add(Objects.requireNonNull(etiquette, "L'étiquette ne peut pas être nulle."));
    }

    public boolean estEnRetard() {
        return echeance != null
                && echeance.isBefore(LocalDate.now())
                && statut != Statut.TERMINEE;
    }

    public boolean supprimerEtiquette(String etiquette) {
        return etiquettes.remove(etiquette);
    }

    @Override
    public int compareTo(Tache autreTache) {
        Objects.requireNonNull(autreTache, "La tâche à comparer ne peut pas être nulle.");

        int comparaisonPriorite = Integer.compare(
                autreTache.priorite.getPoids(), this.priorite.getPoids());
        if (comparaisonPriorite != 0) {
            return comparaisonPriorite;
        }

        if (echeance == null && autreTache.echeance != null) {
            return 1;
        }
        if (echeance != null && autreTache.echeance == null) {
            return -1;
        }
        if (echeance != null) {
            int comparaisonEcheance = echeance.compareTo(autreTache.echeance);
            if (comparaisonEcheance != 0) {
                return comparaisonEcheance;
            }
        }

        if (id == null) {
            return autreTache.id == null ? 0 : -1;
        }
        return autreTache.id == null ? 1 : id.compareTo(autreTache.id);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tache tache = (Tache) o;
        return Objects.equals(id, tache.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Tache{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", description='" + description + '\'' +
                ", statut=" + statut +
                ", priorite=" + priorite +
                ", echeance=" + echeance +
                ", assigne=" + assigne +
                ", etiquettes=" + etiquettes +
                '}';
    }
}
