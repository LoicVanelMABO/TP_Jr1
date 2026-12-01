package Exception;

import Model.Tache;
import Model.Utilisateur;

public class KanbanException extends RuntimeException {
    public KanbanException(String message) {
        super(message);
    }
}

