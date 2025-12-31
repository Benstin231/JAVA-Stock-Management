package yzu.sweetshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValuationResponse {
    private List<ProductValuation> products;
    private Long totalValue;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductValuation {
        private Long productId;
        private String name;
        private Integer price;
        private Integer stock;
        private Long totalValue;
    }
}
