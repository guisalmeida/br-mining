package org.br.mining.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Data
@Builder
@AllArgsConstructor
public class CurrencyPriceDTO {
    public String code;
    public String codein;
    public String name;
    public String high;
    public String low;
    public String varBid;
    @JsonProperty("pctChange")
    public String percentageInterval;
    public String bid;
    public String ask;
    public String timestamp;
    public String create_date;
}
