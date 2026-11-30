package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Projet implements Identifiable<Long> {

    private final Long id;
    private String nom;
    private final List<Tache> taches = new ArrayList<>();

    public Projet(Long id, String nom) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant du projet est obligatoire");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du projet est obligatoire");
        }
        this.id = id;
        this.nom = nom;
    }

    /** Ajoute une tâche. Renvoie false si elle est déjà présente (pas de doublon). */
    public boolean ajouterTache(Tache tache) {
        Objects.requireNonNull(tache, "La tâche ne peut pas être null");
        if (taches.contains(tache)) {
            return false;
        }
        return taches.add(tache);
    }

    /** Retire la tâche d'identifiant donné. Renvoie true si elle a été retirée. */
    public boolean retirerTache(Long id) {
        return taches.removeIf(t -> t.getId().equals(id));
    }

    /** Vue non modifiable de la liste interne. */
    public List<Tache> getTaches() {
        return Collections.unmodifiableList(taches);
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Projet autre)) return false;
        return id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Projet #" + id + " " + nom + " (" + taches.size() + " tâches)";
    }
}
