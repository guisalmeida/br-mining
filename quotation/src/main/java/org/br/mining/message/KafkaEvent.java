package org.br.mining.message;

import jakarta.enterprise.context.ApplicationScoped;

import org.br.mining.dto.QuotationDTO;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class KafkaEvent {

    private final Logger log = LoggerFactory.getLogger(KafkaEvent.class);

    @Channel("quotation")
    Emitter<QuotationDTO> quotationRequestEmitter;

    public void sendNewKafkaEvent(QuotationDTO quotation) {
        log.info("Sending new Kafka event to the topic");

        quotationRequestEmitter.send(quotation).toCompletableFuture().join();
    }
}
