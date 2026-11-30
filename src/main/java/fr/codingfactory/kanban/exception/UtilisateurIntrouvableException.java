package fr.codingfactory.kanban.exception;

public class UtilisateurIntrouvableException extends KanbanException {

    private final Long id;

    public UtilisateurIntrouvableException(Long id) {
        super("Utilisateur #" + id + " introuvable");
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
