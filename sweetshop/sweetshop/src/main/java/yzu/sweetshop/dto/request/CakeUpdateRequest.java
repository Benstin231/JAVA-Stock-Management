package yzu.sweetshop.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CakeUpdateRequest {
    private String name;

    @Positive(message = "價格必須為正整數")
    private Integer price;

    @Size(max = 500, message = "描述不能超過500字")
    private String description;

    private Boolean isAvailable;

    //修改商品時可以設定過去的日期
    private LocalDate expireDate;
    
    private String image;
}