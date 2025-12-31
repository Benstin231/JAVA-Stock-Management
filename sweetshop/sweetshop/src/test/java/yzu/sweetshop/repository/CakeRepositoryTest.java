package yzu.sweetshop.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import yzu.sweetshop.exception.CakeNotFoundException;
import yzu.sweetshop.model.Cake;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CakeRepository 單元測試")
class CakeRepositoryTest {

    private CakeRepository repository;

    @BeforeEach
    void setUp() {
        repository = new CakeRepository();
    }

    @Test
    @DisplayName("儲存新蛋糕 - 應自動產生 ID")
    void save_withNullId_shouldGenerateId() {
        Cake cake = Cake.builder()
                .name("草莓蛋糕")
                .price(350)
                .stock(5)
                .isAvailable(true)
                .build();

        Cake saved = repository.save(cake);

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals("草莓蛋糕", saved.getName());
    }

    @Test
    @DisplayName("儲存蛋糕 - 應保留現有 ID")
    void save_withExistingId_shouldKeepId() {
        Cake cake = Cake.builder()
                .id(100L)
                .name("巧克力蛋糕")
                .price(400)
                .stock(3)
                .build();

        Cake saved = repository.save(cake);

        assertEquals(100L, saved.getId());
    }

    @Test
    @DisplayName("根據 ID 查找 - 存在時應返回蛋糕")
    void findById_whenExists_shouldReturnCake() {
        Cake cake = Cake.builder()
                .name("起司蛋糕")
                .price(380)
                .stock(4)
                .build();
        repository.save(cake);

        Optional<Cake> found = repository.findById(1L);

        assertTrue(found.isPresent());
        assertEquals("起司蛋糕", found.get().getName());
    }

    @Test
    @DisplayName("根據 ID 查找 - 不存在時應返回空")
    void findById_whenNotExists_shouldReturnEmpty() {
        Optional<Cake> found = repository.findById(999L);

        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("getById - 不存在時應拋出例外")
    void getById_whenNotExists_shouldThrowException() {
        assertThrows(CakeNotFoundException.class, () -> {
            repository.getById(999L);
        });
    }

    @Test
    @DisplayName("findAll - 應返回所有蛋糕的副本")
    void findAll_shouldReturnCopyOfCakes() {
        repository.save(Cake.builder().name("蛋糕1").price(300).stock(5).build());
        repository.save(Cake.builder().name("蛋糕2").price(400).stock(3).build());

        Collection<Cake> cakes = repository.findAll();

        assertEquals(2, cakes.size());
        // 驗證是副本而非直接引用
        cakes.clear();
        assertEquals(2, repository.findAll().size());
    }

    @Test
    @DisplayName("刪除蛋糕 - 存在時應成功刪除")
    void deleteById_whenExists_shouldReturnTrue() {
        repository.save(Cake.builder().name("蛋糕").price(300).stock(5).build());

        boolean result = repository.deleteById(1L);

        assertTrue(result);
        assertTrue(repository.findById(1L).isEmpty());
    }

    @Test
    @DisplayName("刪除蛋糕 - 不存在時應返回 false")
    void deleteById_whenNotExists_shouldReturnFalse() {
        boolean result = repository.deleteById(999L);

        assertFalse(result);
    }

    @Test
    @DisplayName("蛋糕 copy 方法 - 應包含所有欄位")
    void cakeCopy_shouldIncludeAllFields() {
        Cake original = Cake.builder()
                .id(1L)
                .name("測試蛋糕")
                .price(500)
                .description("美味的蛋糕")
                .isAvailable(true)
                .expireDate(LocalDate.now().plusDays(7))
                .image("cake.jpg")
                .stock(10)
                .build();

        Cake copy = original.copy();

        assertEquals(original.getId(), copy.getId());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getPrice(), copy.getPrice());
        assertEquals(original.getDescription(), copy.getDescription());
        assertEquals(original.getIsAvailable(), copy.getIsAvailable());
        assertEquals(original.getExpireDate(), copy.getExpireDate());
        assertEquals(original.getImage(), copy.getImage());
        assertEquals(original.getStock(), copy.getStock());
    }
}
