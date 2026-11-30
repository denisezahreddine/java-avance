package fr.codingfactory.kanban.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Implémentation en mémoire, générique : une seule classe pour toutes les entités.
 */
public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {

    private final Map<ID, T> stockage = new LinkedHashMap<>();
    private final Supplier<ID> generateurId;

    /** Repository sans génération automatique d'identifiants. */
    public InMemoryRepository() {
        this(null);
    }

    /** Bonus : repository avec un générateur d'identifiants (ex. AtomicLong::incrementAndGet). */
    public InMemoryRepository(Supplier<ID> generateurId) {
        this.generateurId = generateurId;
    }

    /** Renvoie un nouvel identifiant fourni par le générateur. */
    public ID nextId() {
        if (generateurId == null) {
            throw new IllegalStateException("Aucun générateur d'identifiants configuré");
        }
        return generateurId.get();
    }

    @Override
    public T save(T entite) {
        if (entite == null) {
            throw new IllegalArgumentException("Impossible d'enregistrer une entité null");
        }
        if (entite.getId() == null) {
            throw new IllegalArgumentException("Impossible d'enregistrer une entité sans identifiant");
        }
        stockage.put(entite.getId(), entite);
        return entite;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(id == null ? null : stockage.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(stockage.values());
    }

    @Override
    public List<T> findAll(Predicate<? super T> filtre) {
        return stockage.values().stream().filter(filtre).toList();
    }

    @Override
    public boolean deleteById(ID id) {
        return stockage.remove(id) != null;
    }

    @Override
    public long count() {
        return stockage.size();
    }
}
