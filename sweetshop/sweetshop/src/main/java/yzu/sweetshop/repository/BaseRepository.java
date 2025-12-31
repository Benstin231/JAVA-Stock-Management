package yzu.sweetshop.repository;

import java.util.Collection;
import java.util.Optional;

/**
 * 泛型 Repository 介面，定義基本的 CRUD 操作
 * @param <T> 實體類型
 * @param <ID> ID 類型
 */
public interface BaseRepository<T, ID> {

    /**
     * 儲存實體，若 ID 為空則自動生成
     * @param entity 要儲存的實體
     * @return 儲存後的實體
     */
    T save(T entity);

    /**
     * 根據 ID 查找實體
     * @param id 實體 ID
     * @return Optional 包裝的實體
     */
    Optional<T> findById(ID id);

    /**
     * 根據 ID 取得實體，若不存在則拋出例外
     * @param id 實體 ID
     * @return 實體
     * @throws RuntimeException 當實體不存在時
     */
    T getById(ID id);

    /**
     * 取得所有實體的安全副本
     * @return 實體集合的副本
     */
    Collection<T> findAll();
}
