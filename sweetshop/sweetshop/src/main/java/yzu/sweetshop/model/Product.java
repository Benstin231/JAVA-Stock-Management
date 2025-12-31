package yzu.sweetshop.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private Long id;
    private String name;
    private Integer price;
    private String description;
    private Boolean isAvailable;
    private LocalDate expireDate;
    private Integer stock;

    public Product copy() {
        return Product.builder()
                .id(this.id)
                .name(this.name)
                .price(this.price)
                .description(this.description)
                .isAvailable(this.isAvailable)
                .expireDate(this.expireDate)
                .stock(this.stock)
                .build();
    }
}
