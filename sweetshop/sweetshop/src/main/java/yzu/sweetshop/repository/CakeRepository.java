package yzu.sweetshop.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import yzu.sweetshop.exception.CakeNotFoundException;
import yzu.sweetshop.model.Cake;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class CakeRepository {
    private final ConcurrentHashMap<Long, Cake> cakes = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Cake save(Cake cake) {
        if (cake.getId() == null) {
            cake.setId(idGenerator.getAndIncrement());
        }
        cakes.put(cake.getId(), cake);
        log.debug("蛋糕已保存: ID={}, 名稱={}", cake.getId(), cake.getName());
        return cake;
    }

    public Optional<Cake> findById(Long id) {
        return Optional.ofNullable(cakes.get(id));
    }

    public Cake getById(Long id) {
        return findById(id).orElseThrow(() -> new CakeNotFoundException(id));
    }

    public Collection<Cake> findAll() {
        return cakes.values();
    }

    public boolean deleteById(Long id) {
        Cake removed = cakes.remove(id);
        if (removed != null) {
            log.debug("蛋糕已刪除: ID={}, 名稱={}", id, removed.getName());
            return true;
        }
        return false;
    }
}
