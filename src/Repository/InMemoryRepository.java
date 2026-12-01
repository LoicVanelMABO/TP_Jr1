package Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import Exception.KanbanException;

public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {
    private final Map<ID, T> entities = new LinkedHashMap<>();

    @Override
    public T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("L'entité ne peut pas être nulle.");
        }
        ID id = entity.getId();
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de l'entité ne peut pas être nul.");
        }
        entities.put(id, entity);
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(entities.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(entities.values());
    }

    @Override
    public List<T> findAll(Predicate<? super T> filter) {
        return entities.values().stream().filter(filter).toList();
    }

    @Override
    public boolean deleteById(ID id) {
        return entities.remove(id) != null;
    }

    @Override
    public long count() {
        return entities.size();
    }
}
