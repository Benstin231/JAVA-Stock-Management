package yzu.sweetshop.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
public class CurrencyApiResponse {
    private String date;

    @JsonProperty("twd")
    private Map<String, Double> rates;
}
