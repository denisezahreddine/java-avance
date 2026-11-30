package fr.codingfactory.kanban;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.exception.UtilisateurIntrouvableException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.InMemoryRepository;
import fr.codingfactory.kanban.repository.Repository;
import fr.codingfactory.kanban.service.Statistiques;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class App {

    private static final DateTimeFormatter JJ_MM = DateTimeFormatter.ofPattern("dd/MM");

    public static void main(String[] args) {
        // ---------- Repositories : une seule classe générique pour les trois ----------
        Repository<Utilisateur, Long> utilisateurs = new InMemoryRepository<>();
        InMemoryRepository<Tache, Long> taches = new InMemoryRepository<>(new AtomicLong()::incrementAndGet);
        Repository<Projet, Long> projets = new InMemoryRepository<>();

        // ---------- Utilisateurs ----------
        Utilisateur alice = utilisateurs.save(new Utilisateur(1L, "Alice", "alice@kanban.fr"));
        Utilisateur bob = utilisateurs.save(new Utilisateur(2L, "Bob", "bob@kanban.fr"));
        Utilisateur chloe = utilisateurs.save(new Utilisateur(3L, "Chloé", "chloe@kanban.fr"));

        // ---------- Projet ----------
        Projet projet = projets.save(new Projet(1L, "KanbanBoard"));

        // ---------- Tâches ----------
        LocalDate auj = LocalDate.now();

        Tache t1 = creer(taches, projet, "Écrire la page de connexion", Priorite.HAUTE, auj.plusDays(3), bob, "front", "auth");
        Tache t2 = creer(taches, projet, "Configurer l'intégration continue", Priorite.MOYENNE, auj.plusDays(10), null, "devops");
        Tache t3 = creer(taches, projet, "Corriger la fuite mémoire", Priorite.CRITIQUE, auj.plusDays(1), alice, "bug", "backend");
        Tache t4 = creer(taches, projet, "Mettre à jour la doc", Priorite.BASSE, auj.minusDays(5), chloe, "doc");
        Tache t5 = creer(taches, projet, "Concevoir le schéma de base", Priorite.HAUTE, auj.minusDays(2), alice, "backend", "bdd");
        Tache t6 = creer(taches, projet, "Ajouter le mode sombre", Priorite.BASSE, null, null, "front", "ux");
        Tache t7 = creer(taches, projet, "Revue du module paiement", Priorite.CRITIQUE, auj.minusDays(1), bob, "backend", "paiement");
        Tache t8 = creer(taches, projet, "Optimiser les requêtes SQL", Priorite.MOYENNE, auj.plusDays(7), chloe, "backend", "bdd", "perf");
        Tache t9 = creer(taches, projet, "Créer la maquette du tableau", Priorite.MOYENNE, auj.minusDays(8), chloe, "ux");
        Tache t10 = creer(taches, projet, "Mettre en place le logging", Priorite.BASSE, auj.minusDays(15), alice, "devops");
        Tache t11 = creer(taches, projet, "Corriger l'export CSV", Priorite.HAUTE, auj.minusDays(3), bob, "bug");
        Tache t12 = creer(taches, projet, "Rédiger les tests de l'API", Priorite.CRITIQUE, auj.plusDays(14), null, "tests", "backend");

        // Faire avancer les tâches (transitions autorisées uniquement)
        avancer(t3, Statut.EN_COURS);
        avancer(t5, Statut.EN_COURS);
        avancer(t8, Statut.EN_COURS);
        avancer(t7, Statut.EN_COURS, Statut.EN_REVUE);
        avancer(t11, Statut.EN_COURS, Statut.EN_REVUE);
        avancer(t9, Statut.EN_COURS, Statut.EN_REVUE, Statut.TERMINEE);
        avancer(t10, Statut.EN_COURS, Statut.EN_REVUE, Statut.TERMINEE);
        avancer(t12, Statut.EN_COURS, Statut.EN_REVUE, Statut.TERMINEE);

        System.out.println("Projet : " + projet + " — " + utilisateurs.count() + " utilisateurs");
        System.out.println();

        // ---------- 1. Le tableau, colonne par colonne ----------
        afficherTableau(projet);

        // ---------- 2. Les statistiques ----------
        Statistiques stats = new Statistiques(taches.findAll());
        afficherStatistiques(stats);

        // ---------- 3. Recherche d'une tâche inexistante ----------
        System.out.println("=== GESTION DES ERREURS ===");
        try {
            Tache introuvable = taches.findById(99L).orElseThrow(() -> new TacheIntrouvableException(99L));
            System.out.println(introuvable);
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur        : " + e.getMessage());
        }

        try {
            utilisateurs.findById(42L).orElseThrow(() -> new UtilisateurIntrouvableException(42L));
        } catch (UtilisateurIntrouvableException e) {
            System.out.println("Erreur        : " + e.getMessage());
        }

        // ---------- 4. Transitions interdites ----------
        try {
            t9.changerStatut(Statut.A_FAIRE);           // TERMINEE -> A_FAIRE
        } catch (KanbanException e) {
            System.out.println("Erreur        : " + e.getMessage());
        }
        try {
            t2.changerStatut(Statut.TERMINEE);          // A_FAIRE -> TERMINEE
        } catch (KanbanException e) {
            System.out.println("Erreur        : " + e.getMessage());
        }

        // Validation du record Utilisateur
        try {
            new Utilisateur(4L, "David", "email-invalide");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur        : " + e.getMessage());
        }

        // Les listes renvoyées sont non modifiables
        try {
            projet.getTaches().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Protégé       : getTaches() est une vue non modifiable");
        }

        // Pas de doublon dans un projet
        System.out.println("Ajout doublon : " + (projet.ajouterTache(t1) ? "accepté" : "refusé"));
    }

    // ===================================================================

    private static Tache creer(InMemoryRepository<Tache, Long> repo, Projet projet, String titre,
                               Priorite priorite, LocalDate echeance, Utilisateur assigne,
                               String... etiquettes) {
        Tache t = new Tache(repo.nextId(), titre, "", priorite, echeance);
        t.assigner(assigne);
        List.of(etiquettes).forEach(t::ajouterEtiquette);
        repo.save(t);
        projet.ajouterTache(t);
        return t;
    }

    private static void avancer(Tache tache, Statut... etapes) {
        List.of(etapes).forEach(tache::changerStatut);
    }

    private static void afficherTableau(Projet projet) {
        for (Statut statut : Statut.values()) {
            List<Tache> colonne = projet.getTaches().stream()
                    .filter(t -> t.getStatut() == statut)
                    .sorted()
                    .toList();
            System.out.println("=== " + statut.getLibelle().toUpperCase() + " (" + colonne.size() + ") ===");
            colonne.forEach(t -> System.out.println(ligne(t)));
            System.out.println();
        }
    }

    private static String ligne(Tache t) {
        String echeance = t.getEcheance() == null ? "sans échéance" : "échéance " + t.getEcheance().format(JJ_MM);
        String assigne = t.getAssigne() == null ? "(non assignée)" : t.getAssigne().nom();
        String retard = t.estEnRetard() ? "  ⚠ EN RETARD" : "";
        return String.format("#%-3d %-11s %-36s %-17s %-15s%s",
                t.getId(), "[" + t.getPriorite() + "]", t.getTitre(), echeance, assigne, retard);
    }

    private static String courte(Tache t) {
        return "#" + t.getId() + " " + t.getTitre();
    }

    private static void afficherStatistiques(Statistiques stats) {
        System.out.println("=== STATISTIQUES ===");
        System.out.println("Par statut    : " + stats.nombreParStatut());
        System.out.println(String.format(Locale.FRANCE, "Avancement    : %.1f %%", stats.tauxAvancement()));
        System.out.println("En retard     : " + stats.enRetard().stream()
                .map(App::courte).collect(Collectors.joining(", ")));
        System.out.println("Charge        : " + stats.chargeParUtilisateur().entrySet().stream()
                .map(e -> e.getKey().nom() + "=" + e.getValue())
                .collect(Collectors.joining(", ", "{", "}")));
        System.out.println("Top 3         : " + stats.plusPrioritaires(3).stream()
                .map(App::courte).collect(Collectors.joining(", ")));
        System.out.println("Étiquettes    : " + stats.toutesLesEtiquettes());
        System.out.println("Prochaine     : " + stats.prochaineEcheance()
                .map(t -> courte(t) + " (" + t.getEcheance().format(JJ_MM) + ")")
                .orElse("aucune"));
        System.out.println("Résumé par personne :");
        stats.resumeParUtilisateur().lines().forEach(l -> System.out.println("   " + l));

        System.out.println("Partition retard : " + stats.partitionRetard().get(true).size()
                + " en retard / " + stats.partitionRetard().get(false).size() + " dans les temps");
        System.out.println("Délai moyen   : " + stats.delaiMoyenParPriorite().entrySet().stream()
                .map(e -> e.getKey() + "=" + String.format(Locale.FRANCE, "%.1f j", e.getValue()))
                .collect(Collectors.joining(", ", "{", "}")));
        System.out.println("Tri par titre : " + stats.trier(Comparator.comparing(Tache::getTitre)).stream()
                .limit(3).map(App::courte).collect(Collectors.joining(", ")) + ", ...");
        System.out.println("Recherche 'bdd' : " + stats.rechercher("BDD").stream()
                .map(App::courte).collect(Collectors.joining(", ")));
        System.out.println();
    }
}
