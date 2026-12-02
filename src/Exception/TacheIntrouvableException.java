package Exception;

import Model.Tache;

public class TacheIntrouvableException extends KanbanException {
    public TacheIntrouvableException(Long id) {
        super("La tâche #" + id + " est introuvable.");
    }
}
