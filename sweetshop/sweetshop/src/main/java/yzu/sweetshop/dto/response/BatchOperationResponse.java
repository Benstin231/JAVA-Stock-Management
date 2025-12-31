package yzu.sweetshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchOperationResponse {
    private List<OperationResult> results;
    private Integer successCount;
    private Integer failureCount;
    private LocalDateTime timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OperationResult {
        private Long productId;
        private String status;
        private Integer newStock;
        private String message;

        public static OperationResult success(Long productId, Integer newStock) {
            return OperationResult.builder()
                    .productId(productId)
                    .status("SUCCESS")
                    .newStock(newStock)
                    .message("操作成功")
                    .build();
        }

        public static OperationResult failure(Long productId, String errorMessage) {
            return OperationResult.builder()
                    .productId(productId)
                    .status("FAILURE")
                    .message(errorMessage)
                    .build();
        }
    }
}
