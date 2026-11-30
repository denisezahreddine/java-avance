package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.exception.TransitionInvalideException;
import fr.codingfactory.kanban.repository.Identifiable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Tache implements Identifiable<Long>, Comparable<Tache> {

    /** Priorité décroissante, puis échéance la plus proche (sans échéance en dernier). */
    private static final Comparator<Tache> ORDRE_NATUREL =
            Comparator.comparing(Tache::getPriorite).reversed()
                    .thenComparing(Tache::getEcheance, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Tache::getId);

    private final Long id;
    private String titre;
    private String description;
    private Statut statut;
    private Priorite priorite;
    private LocalDate echeance;
    private Utilisateur assigne;
    private final Set<String> etiquettes = new LinkedHashSet<>();

    public Tache(Long id, String titre, String description, Priorite priorite, LocalDate echeance) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de la tâche est obligatoire");
        }
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre de la tâche est obligatoire");
        }
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.priorite = Objects.requireNonNull(priorite, "La priorité est obligatoire");
        this.echeance = echeance;
        this.statut = Statut.A_FAIRE;
    }

    public Tache(Long id, String titre, Priorite priorite) {
        this(id, titre, "", priorite, null);
    }

    // ---------- Méthodes métier ----------

    public void assigner(Utilisateur utilisateur) {
        this.assigne = utilisateur;
    }

    /**
     * Change le statut de la tâche.
     * Transitions interdites : TERMINEE -> A_FAIRE et A_FAIRE -> TERMINEE.
     * (Sera refactorisé avec le pattern State mardi.)
     */
    public void changerStatut(Statut nouveau) {
        Objects.requireNonNull(nouveau, "Le statut ne peut pas être null");
        if (statut == Statut.TERMINEE && nouveau == Statut.A_FAIRE) {
            throw new TransitionInvalideException(this, statut, nouveau);
        }
        if (statut == Statut.A_FAIRE && nouveau == Statut.TERMINEE) {
            throw new TransitionInvalideException(this, statut, nouveau);
        }
        this.statut = nouveau;
    }

    public void ajouterEtiquette(String etiquette) {
        if (etiquette == null || etiquette.isBlank()) {
            throw new IllegalArgumentException("Une étiquette ne peut pas être vide");
        }
        etiquettes.add(etiquette.trim().toLowerCase());
    }

    public boolean estEnRetard() {
        return echeance != null
                && echeance.isBefore(LocalDate.now())
                && statut != Statut.TERMINEE;
    }

    public boolean estTerminee() {
        return statut == Statut.TERMINEE;
    }

    // ---------- Getters / setters ----------

    @Override
    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre de la tâche est obligatoire");
        }
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Statut getStatut() {
        return statut;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = Objects.requireNonNull(priorite, "La priorité est obligatoire");
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    public Utilisateur getAssigne() {
        return assigne;
    }

    /** Vue non modifiable des étiquettes. */
    public Set<String> getEtiquettes() {
        return Collections.unmodifiableSet(etiquettes);
    }

    // ---------- equals / hashCode / compareTo / toString ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tache autre)) return false;
        return id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public int compareTo(Tache autre) {
        return ORDRE_NATUREL.compare(this, autre);
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priorite + "] " + titre + " (" + statut + ")";
    }
}
