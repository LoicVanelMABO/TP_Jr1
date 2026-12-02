import Exception.TacheIntrouvableException;
import Model.Priorite;
import Model.Projet;
import Model.Tache;
import Model.Utilisateur;
import Repository.Repository;
import Repository.InMemoryRepository;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {
    //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
    // to see how IntelliJ IDEA suggests fixing it.
    IO.println(String.format("Hello and welcome!"));

    for (int i = 1; i <= 5; i++) {
        //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
        // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
        IO.println("i = " + i);
    }

    Repository<Utilisateur, Long> utilisateurs = new InMemoryRepository<Utilisateur, Long>();
    Repository<Tache, Long> taches = new InMemoryRepository<Tache,Long>();
    Repository<Projet, Long> projets = new InMemoryRepository<Projet, Long>();

    Long idTache = 1L;
    taches.save(new Tache(idTache, "Préparer le projet", Priorite.MOYENNE));
    Tache tache = taches.findById(idTache)
            .orElseThrow(() -> new TacheIntrouvableException(idTache));
    IO.println(tache);

}
