package fr.codingfactory.kanban.exception;

import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;

public class TransitionInvalideException extends KanbanException {

    private final Statut depart;
    private final Statut arrivee;

    public TransitionInvalideException(Tache tache, Statut depart, Statut arrivee) {
        super("Transition interdite pour la tâche #" + tache.getId()
                + " : " + depart + " -> " + arrivee);
        this.depart = depart;
        this.arrivee = arrivee;
    }

    public Statut getDepart() {
        return depart;
    }

    public Statut getArrivee() {
        return arrivee;
    }
}
