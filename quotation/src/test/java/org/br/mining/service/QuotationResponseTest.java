package org.br.mining.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.br.mining.client.CurrentPriceClient;
import org.br.mining.dto.CurrencyPriceDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuotationResponseTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void extractsRequestedPairAndPercentageFromApiResponse() throws Exception {
        String json = """
                {
                  "USDBRL": {
                    "code": "USD",
                    "codein": "BRL",
                    "bid": "5.6666",
                    "pctChange": "0.437795"
                  },
                  "EURBRL": {
                    "code": "EUR",
                    "codein": "BRL",
                    "bid": "6.1234",
                    "pctChange": "0.12"
                  }
                }
                """;
        Map<String, CurrencyPriceDTO> prices = objectMapper.readValue(json, new TypeReference<>() {});

        CurrencyPriceDTO price = QuotationService.extractPrice("usd-brl", prices);

        assertEquals("5.6666", price.getBid());
        assertEquals("0.437795", price.getPercentageInterval());
    }

    @Test
    void reportsMissingPairOrBid() {
        IllegalStateException missingPair = assertThrows(IllegalStateException.class,
                () -> QuotationService.extractPrice("USD-BRL", Map.of()));
        assertTrue(missingPair.getMessage().contains("USD-BRL"));

        IllegalStateException missingBid = assertThrows(IllegalStateException.class,
                () -> QuotationService.extractPrice("USD-BRL",
                        Map.of("USDBRL", CurrencyPriceDTO.builder().build())));
        assertTrue(missingBid.getMessage().contains("USD-BRL"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "TEST_LIVE_QUOTATION_API", matches = "true")
    void extractsPriceFromLiveApiResponse() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://economia.awesomeapi.com.br/last/USD-BRL"))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());

        var responseType = objectMapper.getTypeFactory().constructType(
                CurrentPriceClient.class.getMethod("getPriceByPair", String.class).getGenericReturnType());
        Map<String, CurrencyPriceDTO> prices = objectMapper.readValue(response.body(), responseType);
        CurrencyPriceDTO price = QuotationService.extractPrice("USD-BRL", prices);

        assertTrue(new java.math.BigDecimal(price.getBid()).signum() > 0);
        assertTrue(price.getPercentageInterval() != null && !price.getPercentageInterval().isBlank());
    }
}
