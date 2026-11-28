package org.br.mining.message;


import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.br.mining.dto.ProposalDTO;
import org.br.mining.dto.QuotationDTO;
import org.br.mining.service.OpportunityService;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KafkaEvent {
    private final Logger logger = LoggerFactory.getLogger(KafkaEvent.class);

    @Inject
    private OpportunityService opportunityService;

    @Incoming("proposal")
    @Transactional
    public void receiveProposal(ProposalDTO proposal){
        logger.info("Received proposal {}", proposal);
        opportunityService.buildOpportunity(proposal);
    }

    @Incoming("quotation")
    @Blocking
    public void receiveQuotation(QuotationDTO quotation){
        logger.info("Received quotation {}", quotation);
        opportunityService.saveQuotation(quotation);
    }
}
