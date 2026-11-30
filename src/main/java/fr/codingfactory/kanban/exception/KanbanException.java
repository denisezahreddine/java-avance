package fr.codingfactory.kanban.exception;

/** Racine des exceptions métier (non vérifiées). */
public class KanbanException extends RuntimeException {

    public KanbanException(String message) {
        super(message);
    }

    public KanbanException(String message, Throwable cause) {
        super(message, cause);
    }
}
