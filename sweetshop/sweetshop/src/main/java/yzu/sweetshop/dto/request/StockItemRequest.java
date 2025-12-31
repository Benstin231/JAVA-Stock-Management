package yzu.sweetshop.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockItemRequest {
    @NotNull(message = "商品ID不能為空")
    @Positive(message = "商品ID必須為正整數")
    private Long productId;

    @NotNull(message = "數量不能為空")
    @Positive(message = "數量必須為正整數")
    private Integer quantity;

    @Size(max = 500, message = "備註不能超過500字")
    private String note;
}
