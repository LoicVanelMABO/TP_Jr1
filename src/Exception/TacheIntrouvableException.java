package Exception;

import Model.Tache;

public class TacheIntrouvableException extends KanbanException {
    public TacheIntrouvableException(Tache tache) {
        super("La tache #"+tache.getId()+" est introuvable...");
    }
}
