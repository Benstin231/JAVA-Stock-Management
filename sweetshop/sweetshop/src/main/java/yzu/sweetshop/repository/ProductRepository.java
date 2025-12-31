package yzu.sweetshop.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import yzu.sweetshop.exception.InsufficientStockException;
import yzu.sweetshop.exception.ProductNotFoundException;
import yzu.sweetshop.model.Product;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class ProductRepository {
    private final ConcurrentHashMap<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.getAndIncrement());
        }
        products.put(product.getId(), product);
        log.debug("商品已保存: ID={}, 名稱={}", product.getId(), product.getName());
        return product;
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product getById(Long id) {
        return findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Collection<Product> findAll() {
        return products.values();
    }

    public Product updateStock(Long productId, int delta) {
        Product updated = products.computeIfPresent(productId, (id, product) -> {
            int newStock = product.getStock() + delta;
            if (newStock < 0) {
                throw new InsufficientStockException(productId, Math.abs(delta), product.getStock());
            }
            product.setStock(newStock);
            log.debug("商品庫存已更新: ID={}, 變化量={}, 新庫存={}", productId, delta, newStock);
            return product;
        });

        if (updated == null) {
            throw new ProductNotFoundException(productId);
        }
        return updated;
    }

    public Product setStock(Long productId, int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("庫存數量不能為負數");
        }

        Product updated = products.computeIfPresent(productId, (id, product) -> {
            product.setStock(newStock);
            log.debug("商品庫存已設定: ID={}, 新庫存={}", productId, newStock);
            return product;
        });

        if (updated == null) {
            throw new ProductNotFoundException(productId);
        }
        return updated;
    }

    public void clear() {
        products.clear();
        idGenerator.set(1);
        log.debug("商品資料已清空");
    }
}
