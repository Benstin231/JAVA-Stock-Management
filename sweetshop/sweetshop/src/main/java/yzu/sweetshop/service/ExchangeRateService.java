package yzu.sweetshop.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import yzu.sweetshop.dto.external.CurrencyApiResponse;
import yzu.sweetshop.dto.response.ExchangeRateResponse;
import yzu.sweetshop.exception.ExchangeRateApiException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateService {

    private final RestTemplate restTemplate;

    @Value("${exchange-rate.api.url}")
    private String apiUrl;

    @Value("${exchange-rate.cache.ttl:3600}")
    private long cacheTtlSeconds;

    // 簡單的記憶體快取
    private List<ExchangeRateResponse> cachedRates;
    private LocalDateTime lastFetchTime;

    // 貨幣描述對照
    private static final Map<String, String> CURRENCY_DESCRIPTIONS = new HashMap<>() {{
        put("USD", "美金");
        put("JPY", "日圓");
        put("CNY", "人民幣");
        put("TWD", "台幣");
    }};

    // 需要回傳的貨幣
    private static final List<String> REQUIRED_CURRENCIES = List.of("USD", "JPY", "CNY");

    public List<ExchangeRateResponse> getExchangeRates() {
        log.info("取得匯率資訊");

        // 檢查快取是否有效
        if (isCacheValid()) {
            log.info("使用快取的匯率資料");
            return cachedRates;
        }

        try {
            // 從外部API取得資料
            List<ExchangeRateResponse> rates = fetchExchangeRatesFromApi();

            // 更新快取
            cachedRates = rates;
            lastFetchTime = LocalDateTime.now();

            log.info("成功取得並快取匯率資料");
            return rates;

        } catch (Exception e) {
            log.error("取得匯率資料失敗: {}", e.getMessage(), e);

            // 如果有舊的快取資料，回傳快取資料
            if (cachedRates != null && !cachedRates.isEmpty()) {
                log.warn("API失敗，使用過期的快取資料");
                return cachedRates;
            }

            // 完全失敗時回傳預設資料
            log.warn("無可用資料，回傳預設匯率");
            return getFallbackRates();
        }
    }

    private List<ExchangeRateResponse> fetchExchangeRatesFromApi() {
        log.info("從外部API取得匯率: {}", apiUrl);

        try {
            CurrencyApiResponse apiResponse = restTemplate.getForObject(apiUrl, CurrencyApiResponse.class);

            if (apiResponse == null || apiResponse.getRates() == null) {
                throw new ExchangeRateApiException("API回應資料為空");
            }

            List<ExchangeRateResponse> rates = new ArrayList<>();

            // 加入台幣 (基準貨幣)
            rates.add(ExchangeRateResponse.createTWD());

            // 加入其他貨幣
            Map<String, Double> apiRates = apiResponse.getRates();
            for (String currency : REQUIRED_CURRENCIES) {
                String currencyLower = currency.toLowerCase();
                if (apiRates.containsKey(currencyLower)) {
                    Double rate = apiRates.get(currencyLower);
                    rates.add(ExchangeRateResponse.builder()
                            .currency(currency)
                            .rate(rate)
                            .description(CURRENCY_DESCRIPTIONS.get(currency))
                            .build());
                    log.info("取得匯率 - {}: {}", currency, rate);
                } else {
                    log.warn("API回應中缺少貨幣: {}", currency);
                }
            }

            return rates;

        } catch (RestClientException e) {
            throw new ExchangeRateApiException("呼叫外部API失敗", e);
        }
    }

    private boolean isCacheValid() {
        if (cachedRates == null || lastFetchTime == null) {
            return false;
        }

        long secondsSinceLastFetch = java.time.Duration.between(lastFetchTime, LocalDateTime.now()).getSeconds();
        return secondsSinceLastFetch < cacheTtlSeconds;
    }

    private List<ExchangeRateResponse> getFallbackRates() {
        log.info("使用預設匯率資料");

        List<ExchangeRateResponse> fallbackRates = new ArrayList<>();

        // 台幣
        fallbackRates.add(ExchangeRateResponse.createTWD());

        // 預設匯率 (可根據需要調整)
        fallbackRates.add(ExchangeRateResponse.builder()
                .currency("USD")
                .rate(0.032)
                .description("美金")
                .build());

        fallbackRates.add(ExchangeRateResponse.builder()
                .currency("JPY")
                .rate(4.96)
                .description("日圓")
                .build());

        fallbackRates.add(ExchangeRateResponse.builder()
                .currency("CNY")
                .rate(0.223)
                .description("人民幣")
                .build());

        return fallbackRates;
    }
}
