package org.br.mining.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.br.mining.client.CurrentPriceClient;
import org.br.mining.dto.CurrencyPriceDTO;
import org.br.mining.dto.QuotationDTO;
import org.br.mining.entity.QuotationEntity;
import org.br.mining.message.KafkaEvents;
import org.br.mining.repository.QuotationRepository;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@ApplicationScoped
public class QuotationService {
    @Inject
    @RestClient
    CurrentPriceClient currentPriceClient;

    @Inject
    QuotationRepository quotationRepository;

    @Inject
    KafkaEvents kafkaEvents;

    public void getCurrencyPrice(String pair) {
        CurrencyPriceDTO currencyPriceInfo = extractPrice(pair, currentPriceClient.getPriceByPair(pair));
        if (updateCurrentInfoPrice(currencyPriceInfo)) {
            kafkaEvents.sendNewKafkaEvent(QuotationDTO
                    .builder()
                    .currencyPrice(new BigDecimal(currencyPriceInfo.getBid()))
                    .date(new Date())
                    .build()
            );
        }

    }

    static CurrencyPriceDTO extractPrice(String pair, Map<String, CurrencyPriceDTO> prices) {
        String key = pair.replace("-", "").toUpperCase(Locale.ROOT);
        CurrencyPriceDTO price = prices == null ? null : prices.get(key);
        if (price == null || price.getBid() == null) {
            throw new IllegalStateException("Quotation response does not contain a bid for " + pair);
        }
        return price;
    }

    private boolean updateCurrentInfoPrice(CurrencyPriceDTO currencyPriceInfo) {
        BigDecimal currentPrice = new BigDecimal(currencyPriceInfo.getBid());
        boolean updatePrice = false;

        List<QuotationEntity> quotationList = quotationRepository.findAll().list();

        if (quotationList.isEmpty()) {
            saveQuotation(currencyPriceInfo);
            updatePrice = true;
        } else {
            QuotationEntity lastPrice = quotationList.get(quotationList.size() - 1);

            if (currentPrice.floatValue() > lastPrice.getCurrencyPrice().floatValue()) {
                saveQuotation(currencyPriceInfo);
                updatePrice = true;
            }
        }

        return updatePrice;
    }

    private void saveQuotation(CurrencyPriceDTO currencyPriceInfo) {
        QuotationEntity quotation = new QuotationEntity();

        quotation.setDate(new Date());
        quotation.setCurrencyPrice(new BigDecimal(currencyPriceInfo.getBid()));
        quotation.setPercentageInterval(currencyPriceInfo.getPercentageInterval());
        quotation.setPair(String.format("%s-%s", currencyPriceInfo.getCode(), currencyPriceInfo.getCodein()));

        quotationRepository.persist(quotation);
    }
}
