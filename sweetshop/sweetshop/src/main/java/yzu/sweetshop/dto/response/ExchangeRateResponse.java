package yzu.sweetshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRateResponse {
    private String currency;
    private Double rate;
    private String description;

    public static ExchangeRateResponse createTWD() {
        return ExchangeRateResponse.builder()
                .currency("TWD")
                .rate(1.0)
                .description("台幣")
                .build();
    }
}
