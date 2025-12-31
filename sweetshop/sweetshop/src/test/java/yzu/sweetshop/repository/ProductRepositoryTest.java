package yzu.sweetshop.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import yzu.sweetshop.exception.InsufficientStockException;
import yzu.sweetshop.exception.ProductNotFoundException;
import yzu.sweetshop.model.Product;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductRepository 單元測試")
class ProductRepositoryTest {

    private ProductRepository repository;

    @BeforeEach
    void setUp() {
        repository = new ProductRepository();
    }

    @Test
    @DisplayName("儲存新商品 - 應自動產生 ID")
    void save_withNullId_shouldGenerateId() {
        Product product = Product.builder()
                .name("測試商品")
                .price(100)
                .stock(10)
                .build();

        Product saved = repository.save(product);

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals("測試商品", saved.getName());
    }

    @Test
    @DisplayName("儲存商品 - 應保留現有 ID")
    void save_withExistingId_shouldKeepId() {
        Product product = Product.builder()
                .id(100L)
                .name("測試商品")
                .price(100)
                .stock(10)
                .build();

        Product saved = repository.save(product);

        assertEquals(100L, saved.getId());
    }

    @Test
    @DisplayName("根據 ID 查找 - 存在時應返回商品")
    void findById_whenExists_shouldReturnProduct() {
        Product product = Product.builder()
                .name("測試商品")
                .price(100)
                .stock(10)
                .build();
        repository.save(product);

        Optional<Product> found = repository.findById(1L);

        assertTrue(found.isPresent());
        assertEquals("測試商品", found.get().getName());
    }

    @Test
    @DisplayName("根據 ID 查找 - 不存在時應返回空")
    void findById_whenNotExists_shouldReturnEmpty() {
        Optional<Product> found = repository.findById(999L);

        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("getById - 不存在時應拋出例外")
    void getById_whenNotExists_shouldThrowException() {
        assertThrows(ProductNotFoundException.class, () -> {
            repository.getById(999L);
        });
    }

    @Test
    @DisplayName("findAll - 應返回所有商品的副本")
    void findAll_shouldReturnCopyOfProducts() {
        repository.save(Product.builder().name("商品1").price(100).stock(10).build());
        repository.save(Product.builder().name("商品2").price(200).stock(20).build());

        Collection<Product> products = repository.findAll();

        assertEquals(2, products.size());
        // 驗證是副本而非直接引用
        products.clear();
        assertEquals(2, repository.findAll().size());
    }

    @Test
    @DisplayName("更新庫存 - 正常增加")
    void updateStock_increase_shouldSucceed() {
        Product product = Product.builder().name("商品").price(100).stock(10).build();
        repository.save(product);

        Product updated = repository.updateStock(1L, 5);

        assertEquals(15, updated.getStock());
    }

    @Test
    @DisplayName("更新庫存 - 正常減少")
    void updateStock_decrease_shouldSucceed() {
        Product product = Product.builder().name("商品").price(100).stock(10).build();
        repository.save(product);

        Product updated = repository.updateStock(1L, -3);

        assertEquals(7, updated.getStock());
    }

    @Test
    @DisplayName("更新庫存 - 庫存不足應拋出例外")
    void updateStock_insufficientStock_shouldThrowException() {
        Product product = Product.builder().name("商品").price(100).stock(5).build();
        repository.save(product);

        assertThrows(InsufficientStockException.class, () -> {
            repository.updateStock(1L, -10);
        });
    }

    @Test
    @DisplayName("更新庫存 - 商品不存在應拋出例外")
    void updateStock_productNotFound_shouldThrowException() {
        assertThrows(ProductNotFoundException.class, () -> {
            repository.updateStock(999L, 5);
        });
    }

    @Test
    @DisplayName("設定庫存 - 應更新為新值")
    void setStock_shouldUpdateToNewValue() {
        Product product = Product.builder().name("商品").price(100).stock(10).build();
        repository.save(product);

        Product updated = repository.setStock(1L, 50);

        assertEquals(50, updated.getStock());
    }

    @Test
    @DisplayName("設定庫存 - 負數應拋出例外")
    void setStock_negativeValue_shouldThrowException() {
        Product product = Product.builder().name("商品").price(100).stock(10).build();
        repository.save(product);

        assertThrows(IllegalArgumentException.class, () -> {
            repository.setStock(1L, -5);
        });
    }

    @Test
    @DisplayName("清空 - 應移除所有商品並重置 ID")
    void clear_shouldRemoveAllProducts() {
        repository.save(Product.builder().name("商品1").price(100).stock(10).build());
        repository.save(Product.builder().name("商品2").price(200).stock(20).build());

        repository.clear();

        assertEquals(0, repository.findAll().size());
        // 驗證 ID 重置
        Product newProduct = repository.save(Product.builder().name("新商品").price(100).stock(10).build());
        assertEquals(1L, newProduct.getId());
    }
}
