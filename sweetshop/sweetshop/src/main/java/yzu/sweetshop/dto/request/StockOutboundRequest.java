package yzu.sweetshop.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockOutboundRequest {
    @NotEmpty(message = "出庫項目不能為空")
    @Valid
    private List<StockItemRequest> items;
}
