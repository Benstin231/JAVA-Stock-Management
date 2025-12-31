package yzu.sweetshop.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CakeRequest {
    @NotBlank(message = "蛋糕名稱不能為空")
    private String name;

    @NotNull(message = "價格不能為空")
    @Positive(message = "價格必須為正整數")
    private Integer price;

    @Size(max = 500, message = "描述不能超過500字")
    private String description;

    @NotNull(message = "是否可用不能為空")
    private Boolean isAvailable;

    @NotNull(message = "到期日不能為空")
    //可以接受過去的日期進行測試
    private LocalDate expireDate;
    
    private String image; // 圖片
}