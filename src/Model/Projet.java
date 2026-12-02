package Model;

import Repository.Identifiable;

import java.util.ArrayList;
import java.util.List;

public class Projet implements Identifiable<Long> {
    private final Long id;
    private final String nom;
    private final List<Tache> Taches;

    @Override
    public Long getId() {
        return id;
    }

    public Projet(Long id, String nom, List<Tache> taches) {
        this.id = id;
        this.nom = nom;
        Taches = new ArrayList<>(taches);
    }

    public String getNom() {
        return nom;
    }

    public List<Tache> getTaches() {
        return List.copyOf(Taches);
    }

    public void ajouterTache(Tache tache){
        for(Tache tach : Taches){
            if(tach.equals(tache)){
                return;
            }
        }
        this.Taches.add(tache);
    }

    public void retirerTache(Tache tache){
        this.Taches.remove(tache);
    }
}
