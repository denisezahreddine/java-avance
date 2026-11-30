package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Statistiques sur un ensemble de tâches.
 * Contrainte : aucune boucle for / while, uniquement des streams.
 */
public class Statistiques {

    /** Tri des utilisateurs par nom, pour un affichage stable. */
    private static final Comparator<Utilisateur> PAR_NOM = Comparator.comparing(Utilisateur::nom);

    private final List<Tache> taches;

    public Statistiques(Collection<Tache> taches) {
        this.taches = List.copyOf(taches);
    }

    /** Nombre de tâches dans chaque colonne, y compris les colonnes vides (EnumMap). */
    public Map<Statut, Long> nombreParStatut() {
        return Arrays.stream(Statut.values())
                .collect(Collectors.toMap(
                        Function.identity(),
                        s -> taches.stream().filter(t -> t.getStatut() == s).count(),
                        (a, b) -> a,
                        () -> new EnumMap<>(Statut.class)));
    }

    /** Tâches en retard, de la plus ancienne échéance à la plus récente. */
    public List<Tache> enRetard() {
        return taches.stream()
                .filter(Tache::estEnRetard)
                .sorted(Comparator.comparing(Tache::getEcheance))
                .toList();
    }

    /** Nombre de tâches non terminées par personne (tâches non assignées ignorées). */
    public Map<Utilisateur, Long> chargeParUtilisateur() {
        return taches.stream()
                .filter(t -> !t.estTerminee())
                .filter(t -> t.getAssigne() != null)
                .collect(Collectors.groupingBy(
                        Tache::getAssigne,
                        () -> new TreeMap<>(PAR_NOM),
                        Collectors.counting()));
    }

    /** Les n tâches non terminées les plus prioritaires (ordre de compareTo). */
    public List<Tache> plusPrioritaires(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n doit être positif : " + n);
        }
        return taches.stream()
                .filter(t -> !t.estTerminee())
                .sorted()
                .limit(n)
                .toList();
    }

    /** Pourcentage de tâches terminées (0 si aucune tâche). */
    public double tauxAvancement() {
        if (taches.isEmpty()) {
            return 0;
        }
        long terminees = taches.stream().filter(Tache::estTerminee).count();
        return terminees * 100.0 / taches.size();
    }

    /** Toutes les étiquettes utilisées, triées alphabétiquement. */
    public Set<String> toutesLesEtiquettes() {
        return taches.stream()
                .flatMap(t -> t.getEtiquettes().stream())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** Tâche non terminée dont l'échéance est la plus proche. */
    public Optional<Tache> prochaineEcheance() {
        return taches.stream()
                .filter(t -> !t.estTerminee())
                .filter(t -> t.getEcheance() != null)
                .min(Comparator.comparing(Tache::getEcheance));
    }

    /** Une ligne par personne : "Alice : Tâche A, Tâche B". */
    public String resumeParUtilisateur() {
        return taches.stream()
                .filter(t -> t.getAssigne() != null)
                .collect(Collectors.groupingBy(
                        Tache::getAssigne,
                        () -> new TreeMap<>(PAR_NOM),
                        Collectors.mapping(Tache::getTitre, Collectors.joining(", "))))
                .entrySet().stream()
                .map(e -> e.getKey().nom() + " : " + e.getValue())
                .collect(Collectors.joining(System.lineSeparator()));
    }

    // ---------- Pour aller plus loin ----------

    /** true -> tâches en retard, false -> les autres. */
    public Map<Boolean, List<Tache>> partitionRetard() {
        return taches.stream()
                .collect(Collectors.partitioningBy(Tache::estEnRetard));
    }

    /**
     * Nombre moyen de jours restants avant l'échéance, par priorité
     * (tâches non terminées ayant une échéance ; négatif = en retard).
     */
    public Map<Priorite, Double> delaiMoyenParPriorite() {
        LocalDate aujourdhui = LocalDate.now();
        return taches.stream()
                .filter(t -> !t.estTerminee())
                .filter(t -> t.getEcheance() != null)
                .collect(Collectors.groupingBy(
                        Tache::getPriorite,
                        () -> new EnumMap<>(Priorite.class),
                        Collectors.averagingLong(t -> ChronoUnit.DAYS.between(aujourdhui, t.getEcheance()))));
    }

    // ---------- Bonus ----------

    /** Tri au choix : le critère est une stratégie (pattern Strategy). */
    public List<Tache> trier(Comparator<? super Tache> critere) {
        return taches.stream().sorted(critere).toList();
    }

    /** Tâches dont le titre ou une étiquette contient le mot-clé (insensible à la casse). */
    public List<Tache> rechercher(String motCle) {
        String cle = motCle.toLowerCase(Locale.ROOT);
        return taches.stream()
                .filter(t -> t.getTitre().toLowerCase(Locale.ROOT).contains(cle)
                        || t.getEtiquettes().stream().anyMatch(e -> e.toLowerCase(Locale.ROOT).contains(cle)))
                .toList();
    }
}
