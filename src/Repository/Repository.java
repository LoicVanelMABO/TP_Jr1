package Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface Repository<T extends Identifiable<ID>, ID> {
    T save(T entite);                       // ajoute ou remplace
    Optional<T> findById(ID id) throws TacheIntrouvableException;
    List<T> findAll();
    List<T> findAll(Predicate<? super T> filtre);
    boolean deleteById(ID id);              // true si supprimé
    long count();
}
