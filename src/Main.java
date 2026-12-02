import Exception.TacheIntrouvableException;
import Exception.TransitionInvalideException;
import Model.Priorite;
import Model.Projet;
import Model.Statut;
import Model.Tache;
import Model.Utilisateur;
import Repository.InMemoryRepository;
import Repository.Repository;
import service.Statistiques;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Repository<Utilisateur, Long> utilisateurs = new InMemoryRepository<Utilisateur, Long>();
        Utilisateur alice = utilisateurs.save(
                new Utilisateur(1L, "Alice", "alice@example.com"));
        Utilisateur bob = utilisateurs.save(
                new Utilisateur(2L, "Bob", "bob@example.com"));
        Utilisateur clara = utilisateurs.save(
                new Utilisateur(3L, "Clara", "clara@example.com"));

        List<Tache> donnees = new ArrayList<>();
        donnees.add(creerTache(1L, "Cadrer le projet", "Définir les objectifs",
                Priorite.CRITIQUE, LocalDate.now().minusDays(8), alice, "planning", "client"));
        donnees.add(creerTache(2L, "Créer les maquettes", "Maquettes principales",
                Priorite.HAUTE, LocalDate.now().plusDays(3), alice, "design", "ui"));
        donnees.add(creerTache(3L, "Configurer le dépôt", "Initialiser Git et CI",
                Priorite.MOYENNE, LocalDate.now().plusDays(10), bob, "dev", "ci"));
        donnees.add(creerTache(4L, "Écrire les tests", "Tests unitaires du noyau",
                Priorite.HAUTE, LocalDate.now().minusDays(2), bob, "test", "qualite"));
        donnees.add(creerTache(5L, "Préparer la base", "Modèle relationnel",
                Priorite.MOYENNE, LocalDate.now().plusDays(7), clara, "bdd", "backend"));
        donnees.add(creerTache(6L, "Documenter l'API", "Rédiger les contrats",
                Priorite.BASSE, LocalDate.now().plusDays(14), clara, "documentation", "api"));
        donnees.add(creerTache(7L, "Revoir les accès", "Audit des permissions",
                Priorite.CRITIQUE, LocalDate.now().minusDays(1), null, "securite", "audit"));
        donnees.add(creerTache(8L, "Optimiser les requêtes", "Analyser les requêtes lentes",
                Priorite.HAUTE, LocalDate.now().plusDays(5), null, "performance", "bdd"));
        donnees.add(creerTache(9L, "Valider le design", "Retour utilisateur",
                Priorite.MOYENNE, LocalDate.now().plusDays(2), alice, "design", "validation"));
        donnees.add(creerTache(10L, "Déployer en recette", "Préparer l'environnement",
                Priorite.CRITIQUE, LocalDate.now().plusDays(1), bob, "devops", "deploiement"));
        donnees.add(creerTache(11L, "Formation utilisateur", "Préparer la session",
                Priorite.BASSE, LocalDate.now().plusDays(20), clara, "formation", "support"));
        donnees.add(creerTache(12L, "Clôturer le sprint", "Faire le bilan",
                Priorite.MOYENNE, LocalDate.now().minusDays(3), alice, "agile", "bilan"));

        donnees.get(0).changerStatut(Statut.EN_COURS);
        donnees.get(1).changerStatut(Statut.EN_REVUE);
        donnees.get(2).changerStatut(Statut.A_FAIRE);
        donnees.get(3).changerStatut(Statut.EN_COURS);
        donnees.get(4).changerStatut(Statut.EN_REVUE);
        donnees.get(5).changerStatut(Statut.EN_COURS);
        donnees.get(5).changerStatut(Statut.TERMINEE);
        donnees.get(6).changerStatut(Statut.A_FAIRE);
        donnees.get(7).changerStatut(Statut.EN_COURS);
        donnees.get(8).changerStatut(Statut.EN_REVUE);
        donnees.get(9).changerStatut(Statut.EN_COURS);
        donnees.get(10).changerStatut(Statut.EN_COURS);
        donnees.get(10).changerStatut(Statut.TERMINEE);
        donnees.get(11).changerStatut(Statut.EN_COURS);
        donnees.get(11).changerStatut(Statut.TERMINEE);

        Repository<Tache, Long> taches = new InMemoryRepository<Tache, Long>();
        donnees.forEach(taches::save);

        Projet projet = new Projet(1L, "Refonte e-commerce", new ArrayList<>(donnees));
        Repository<Projet, Long> projets = new InMemoryRepository<Projet, Long>();
        projets.save(projet);

        System.out.println("=== DÉMONSTRATION — KANBAN ===");
        afficherTableau(donnees);

        Statistiques statistiques = new Statistiques();
        afficherStatistiques(statistiques, donnees);

        System.out.println("\n=== Recherche d'une tâche inexistante ===");
        try {
            taches.findById(999L)
                    .orElseThrow(() -> new TacheIntrouvableException(999L));
        } catch (TacheIntrouvableException exception) {
            System.out.println("Erreur interceptée : " + exception.getMessage());
        }

        System.out.println("\n=== Transition interdite ===");
        try {
            Tache transition = taches.findById(12L).orElseThrow();
            transition.changerStatut(Statut.A_FAIRE);
        } catch (TransitionInvalideException exception) {
            System.out.println("Erreur interceptée : " + exception.getMessage());
        }
    }

    private static Tache creerTache(Long id, String titre, String description,
                                    Priorite priorite, LocalDate echeance,
                                    Utilisateur assigne, String... etiquettes) {
        return new Tache(id, titre, description, priorite, echeance, assigne,
                new LinkedHashSet<>(Arrays.asList(etiquettes)));
    }

    private static void afficherTableau(List<Tache> taches) {
        System.out.println("\n--- Tableau des tâches (colonne par colonne) ---");
        afficherColonne("ID", taches, tache -> String.valueOf(tache.getId()));
        afficherColonne("TITRE", taches, Tache::getTitre);
        afficherColonne("STATUT", taches, tache -> tache.getStatut().getLibelle());
        afficherColonne("PRIORITE", taches, tache -> tache.getPriorite().getLibelle());
        afficherColonne("ECHEANCE", taches,
                tache -> tache.getEcheance() == null ? "-" : tache.getEcheance().toString());
        afficherColonne("ASSIGNE", taches,
                tache -> tache.getAssigne() == null ? "NON ASSIGNÉE" : tache.getAssigne().nom());
        afficherColonne("RETARD", taches,
                tache -> tache.estEnRetard() ? "Oui" : "Non");
        afficherColonne("ETIQUETTES", taches,
                tache -> tache.getEtiquettes().toString());
    }

    private static void afficherColonne(String titre, List<Tache> taches,
                                        java.util.function.Function<Tache, String> valeur) {
        System.out.println(titre);
        for (Tache tache : taches) {
            System.out.println("  " + valeur.apply(tache));
        }
    }

    private static void afficherStatistiques(Statistiques stats, List<Tache> taches) {
        System.out.println("\n=== Statistiques ===");
        System.out.println("Nombre par statut : " + stats.nombreParStatut(taches));
        System.out.println("Nombre par statut (avec zéros) : " + stats.nombreParStatut2(taches));

        Map<Boolean, List<Tache>> repartition = stats.partitionRetard(taches);
        System.out.println("Tâches en retard : " + repartition.get(true).size());
        System.out.println("Tâches à jour : " + repartition.get(false).size());

        System.out.println("Délai moyen par priorité : " + stats.delaiMoyenParPriorite(taches));
        System.out.println("Liste des tâches en retard : " +
                stats.enRetard(taches).stream().map(Tache::getTitre).toList());
        System.out.println("Charge non terminée par utilisateur : " +
                stats.chargeParUtilisateur(taches));
        System.out.println("3 tâches les plus prioritaires : " +
                stats.plusPrioritaires(taches, 3).stream().map(Tache::getTitre).toList());
        System.out.printf("Taux d'avancement : %.1f%%%n", stats.tauxAvancement(taches));
        System.out.println("Toutes les étiquettes : " + stats.toutesLesEtiquettes(taches));

        System.out.println("Prochaine échéance : " +
                stats.prochaineEcheance(taches)
                        .map(tache -> tache.getTitre() + " (" + tache.getEcheance() + ")")
                        .orElse("Aucune"));
        System.out.println("Résumé par utilisateur :");
        String resume = stats.resumeParUtilisateur(taches);
        System.out.println(resume.isBlank() ? "Aucune tâche assignée" : resume);
    }
}
