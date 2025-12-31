package yzu.sweetshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import yzu.sweetshop.model.Product;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockResponse {
    private Long productId;
    private String name;
    private Integer price;
    private String description;
    private Boolean isAvailable;
    private LocalDate expireDate;
    private Integer stock;

    public static StockResponse from(Product product) {
        return StockResponse.builder()
                .productId(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .description(product.getDescription())
                .isAvailable(product.getIsAvailable())
                .expireDate(product.getExpireDate())
                .stock(product.getStock())
                .build();
    }
}
