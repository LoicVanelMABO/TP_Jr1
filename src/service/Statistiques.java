package service;

import Model.Priorite;
import Model.Statut;
import Model.Tache;
import Model.Utilisateur;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class Statistiques {
    //Nombre de tâches dans chaque colonne
    public Map<Statut,Long> nombreParStatut(List<Tache> taches) {
        Map<Statut,Long> taskByStatut = taches.stream().collect(Collectors.groupingBy(Tache::getStatut , Collectors.counting()));
        return taskByStatut;
    }

    //Nombre de tâches par statut, y compris les statuts à zéro
    public Map<Statut, Long> nombreParStatut2(List<Tache> taches) {
        return Arrays.stream(Statut.values())
                .collect(Collectors.toMap(
                        statut -> statut,
                        statut -> taches.stream()
                                .filter(tache -> tache.getStatut() == statut)
                                .count(),
                        (premier, second) -> premier,
                        () -> new EnumMap<>(Statut.class)));
    }

    //Partition des tâches selon qu'elles sont en retard ou non
    public Map<Boolean, List<Tache>> partitionRetard(List<Tache> taches) {
        return taches.stream()
                .collect(Collectors.partitioningBy(Tache::estEnRetard));
    }

    //Nombre moyen de jours avant l'échéance, regroupé par priorité
    public Map<Priorite, Double> delaiMoyenParPriorite(List<Tache> taches) {
        LocalDate aujourdHui = LocalDate.now();
        return taches.stream()
                .filter(tache -> tache.getEcheance() != null)
                .collect(Collectors.groupingBy(
                        Tache::getPriorite,
                        () -> new EnumMap<>(Priorite.class),
                        Collectors.averagingDouble(tache ->
                                ChronoUnit.DAYS.between(aujourdHui, tache.getEcheance()))));
    }

    //Tâches en retard, de la plus ancienne échéance à la plus récente
    public List<Tache> enRetard(List<Tache> taches) {
        return taches.stream()
                .filter(Tache::estEnRetard)
                .sorted(Comparator.comparing(Tache::getEcheance))
                .toList();
    }

    //Nombre de tâches non terminées par personne (ignorer les tâches non assignées)
    public Map<Utilisateur, Long> chargeParUtilisateur(List<Tache> taches){
        Map<Utilisateur, Long> chargeByUser = taches.stream().filter(tache -> (tache.getStatut() != Statut.TERMINEE) && (tache.getAssigne()!=null)).collect(Collectors.groupingBy(Tache::getAssigne, Collectors.counting()));
        return  chargeByUser;
    }

    //Copilot
    /*public Map<Utilisateur, Long> chargeParUtilisateur(
            List<Tache> taches, List<Utilisateur> utilisateurs) {

        Map<Utilisateur, Long> charges = taches.stream()
                .filter(tache -> tache.getStatut() != Statut.TERMINEE)
                .map(Tache::getAssigne)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.groupingBy(
                        utilisateur -> utilisateur,
                        Collectors.counting()));

        return utilisateurs.stream()
                .collect(Collectors.toMap(
                        utilisateur -> utilisateur,
                        utilisateur -> charges.getOrDefault(utilisateur, 0L)));
    }*/

    //Les n tâches non terminées les plus prioritaires...(ordre de compareTo)
    public List<Tache> plusPrioritaires(List<Tache> taches, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Le nombre de tâches ne peut pas être négatif.");
        }
        return taches.stream()
                .filter(tache -> tache.getStatut() != Statut.TERMINEE)
                .sorted()
                .limit(n)
                .toList();
    }

    //Pourcentage de tâches terminées (0 si aucune tâche)
    public double tauxAvancement(List<Tache> taches) {
        //return  taches.stream().mapToInt(task-> task.getStatut() != Statut.TERMINEE).average().orElse(0.0)*100;//getAsDouble();
        double termines = taches.stream().filter(task -> task.getStatut() == Statut.TERMINEE).count();

        return taches.isEmpty() ? 0.0 : termines * 100.0 / taches.size();
    }

    //Toutes les étiquettes utilisées, triées alphabétiquement (indice : flatMap)
    public Set<String> toutesLesEtiquettes(List<Tache> taches) {
        return taches.stream()
                .flatMap(tache -> tache.getEtiquettes().stream())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    //Tâche non terminée dont l'échéance est la plus proche
    public Optional<Tache> prochaineEcheance(List<Tache> taches) {
        return taches.stream()
                .filter(tache -> tache.getStatut() != Statut.TERMINEE)
                .filter(tache -> tache.getEcheance() != null)
                .min(Comparator.comparing(Tache::getEcheance));
    }

    //Une ligne par personne : Alice : Tâche A, Tâche B (indice : joining)
    public String resumeParUtilisateur(List<Tache> taches) {
        return taches.stream()
                .filter(tache -> tache.getAssigne() != null)
                .collect(Collectors.groupingBy(
                        Tache::getAssigne,
                        LinkedHashMap::new,
                        Collectors.mapping(Tache::getTitre, Collectors.joining(", "))))
                .entrySet()
                .stream()
                .map(entree -> entree.getKey().nom() + " : " + entree.getValue())
                .collect(Collectors.joining(System.lineSeparator()));
    }
}
