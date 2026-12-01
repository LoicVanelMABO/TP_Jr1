package Exception;

import Model.Utilisateur;

public class UtilisateurIntrouvableException extends KanbanException {
    public UtilisateurIntrouvableException(Utilisateur user) {
        super("L'User #"+user.getId()+" est introuvable...");
    }
}
