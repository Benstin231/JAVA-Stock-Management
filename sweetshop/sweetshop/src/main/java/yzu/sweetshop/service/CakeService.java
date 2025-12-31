package yzu.sweetshop.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import yzu.sweetshop.dto.request.CakeRequest;
import yzu.sweetshop.dto.request.CakeUpdateRequest;
import yzu.sweetshop.dto.response.CakeResponse;
import yzu.sweetshop.exception.CakeNotFoundException;
import yzu.sweetshop.model.Cake;
import yzu.sweetshop.repository.CakeRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CakeService {
    private final CakeRepository cakeRepository;

    public CakeResponse createCake(CakeRequest request) {
        log.info("建立新蛋糕 - 名稱: {}", request.getName());

        Cake cake = Cake.builder()
                .name(request.getName())
                .price(request.getPrice())
                .description(request.getDescription())
                .isAvailable(request.getIsAvailable())
                .expireDate(request.getExpireDate())
                .stock(0)  // Default stock to 0, must be set via Stock API
                .image(request.getImage() != null ? request.getImage() : "mock.jpg")
                .build();

        Cake savedCake = cakeRepository.save(cake);
        log.info("蛋糕建立成功 - ID: {}, 名稱: {}", savedCake.getId(), savedCake.getName());

        return CakeResponse.from(savedCake);
    }

    public List<CakeResponse> getAllCakes() {
        log.info("查詢所有蛋糕列表");
        return cakeRepository.findAll().stream()
                .map(CakeResponse::from)
                .collect(Collectors.toList());
    }

    public CakeResponse getCakeById(Long id) {
        log.info("查詢蛋糕 - ID: {}", id);
        Cake cake = cakeRepository.getById(id);
        return CakeResponse.from(cake);
    }

    public CakeResponse updateCake(Long id, CakeUpdateRequest request) {
        log.info("更新蛋糕資訊 - ID: {}", id);

        Cake existingCake = cakeRepository.getById(id);

        // Merge only non-null fields from update request
        if (request.getName() != null) {
            existingCake.setName(request.getName());
        }
        if (request.getPrice() != null) {
            existingCake.setPrice(request.getPrice());
        }
        if (request.getDescription() != null) {
            existingCake.setDescription(request.getDescription());
        }
        if (request.getIsAvailable() != null) {
            existingCake.setIsAvailable(request.getIsAvailable());
        }
        if (request.getExpireDate() != null) {
            existingCake.setExpireDate(request.getExpireDate());
        }
        
        //同時檢查不為 null 且不是空字串，才更新圖片
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            existingCake.setImage(request.getImage());
        }

        Cake updatedCake = cakeRepository.save(existingCake);
        log.info("蛋糕更新成功 - ID: {}, 名稱: {}", updatedCake.getId(), updatedCake.getName());

        return CakeResponse.from(updatedCake);
    }

    public void deleteCake(Long id) {
        log.info("刪除蛋糕 - ID: {}", id);

        // Check if cake exists first
        cakeRepository.getById(id);

        boolean deleted = cakeRepository.deleteById(id);
        if (!deleted) {
            throw new CakeNotFoundException(id);
        }

        log.info("蛋糕刪除成功 - ID: {}", id);
    }
}