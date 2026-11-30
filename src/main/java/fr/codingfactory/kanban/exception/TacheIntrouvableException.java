package fr.codingfactory.kanban.exception;

public class TacheIntrouvableException extends KanbanException {

    private final Long id;

    public TacheIntrouvableException(Long id) {
        super("Tâche #" + id + " introuvable");
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
