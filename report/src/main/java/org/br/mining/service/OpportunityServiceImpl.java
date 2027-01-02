package org.br.mining.service;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.br.mining.dto.OpportunityDTO;
import org.br.mining.dto.ProposalDTO;
import org.br.mining.dto.QuotationDTO;
import org.br.mining.entity.OpportunityEntity;
import org.br.mining.entity.QuotationEntity;
import org.br.mining.repository.OpportunityRepository;
import org.br.mining.repository.QuotationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@ApplicationScoped
public class OpportunityServiceImpl implements OpportunityService {
    private final Logger logger = LoggerFactory.getLogger(OpportunityServiceImpl.class);

    @Inject
    OpportunityRepository opportunityRepository;

    @Inject
    QuotationRepository quotationRepository;

    @Override
    @Transactional
    @WithSpan
    public void buildOpportunity(ProposalDTO proposal) {
        List<QuotationEntity> quotationEntities = quotationRepository.findAll().list();
        Collections.reverse(quotationEntities);

        OpportunityEntity opportunity = new OpportunityEntity();
        opportunity.setDate(new Date());
        opportunity.setProposalId(proposal.getProposalId());
        opportunity.setCustomer(proposal.getCustomer());
        opportunity.setPriceTonne(proposal.getPriceTonne());

        // Throwing here would nack the message and stop the whole proposal consumer (failure-strategy=fail)
        if (quotationEntities.isEmpty()) {
            logger.warn("No quotation received yet, saving proposal {} without a currency quotation", proposal.getProposalId());
        } else {
            opportunity.setLastCurrencyQuotation(quotationEntities.getFirst().getCurrencyPrice());
        }

        opportunityRepository.persist(opportunity);
    }

    @Override
    @Transactional
    @WithSpan
    public void saveQuotation(QuotationDTO quotation) {
        QuotationEntity quotationEntity = new QuotationEntity();
        quotationEntity.setDate(new Date());
        quotationEntity.setCurrencyPrice(quotation.getCurrencyPrice());

        quotationRepository.persist(quotationEntity);
    }

    @Override
    @WithSpan
    public List<OpportunityDTO> generateOpportunityData() {
        List<OpportunityDTO> opportunities = new ArrayList<>();

        opportunityRepository
                .findAll()
                .stream()
                .forEach(opportunity -> {
                    opportunities.add(OpportunityDTO.builder()
                            .proposalId(opportunity.getProposalId())
                            .customer(opportunity.getCustomer())
                            .priceTonne(opportunity.getPriceTonne())
                            .lastCurrencyQuotation(opportunity.getLastCurrencyQuotation())
                            .build());
                });

        return opportunities;
    }
}
