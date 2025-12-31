package yzu.sweetshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import yzu.sweetshop.model.Cake;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CakeResponse {
    private Long id;
    private String name;
    private Integer price;
    private String description;
    private Boolean isAvailable;
    private LocalDate expireDate;
    private String image; // ★★★ 新增

    public static CakeResponse from(Cake cake) {
        return CakeResponse.builder()
                .id(cake.getId())
                .name(cake.getName())
                .price(cake.getPrice())
                .description(cake.getDescription())
                .isAvailable(cake.getIsAvailable())
                .expireDate(cake.getExpireDate())
             // ★★★ 記得補上這行，不然前端拿不到圖片 ★★★
                .image(cake.getImage()) 
                .build();
    }
}
