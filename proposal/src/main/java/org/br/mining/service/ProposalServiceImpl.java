package org.br.mining.service;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.br.mining.dto.ProposalDTO;
import org.br.mining.dto.ProposalDetailsDTO;
import org.br.mining.entity.ProposalEntity;
import org.br.mining.message.KafkaEvent;
import org.br.mining.repository.ProposalRepository;

import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ProposalServiceImpl implements ProposalService {

    @Inject
    ProposalRepository proposalRepository;

    @Inject
    KafkaEvent kafkaMessages;

    @Override
    @WithSpan
    public ProposalDetailsDTO findFullProposal(long id) {
        return toDetailsDTO(proposalRepository.findById(id));
    }

    @Override
    @WithSpan
    public List<ProposalDetailsDTO> findAllProposals() {
        return proposalRepository.listAll().stream()
                .map(this::toDetailsDTO)
                .toList();
    }

    private ProposalDetailsDTO toDetailsDTO(ProposalEntity proposal) {
        return ProposalDetailsDTO.builder()
                .proposalId(proposal.getId())
                .customer(proposal.getCustomer())
                .priceTonne(proposal.getPriceTonne())
                .tonnes(proposal.getTonnes())
                .country(proposal.getCountry())
                .proposalValidityDays(proposal.getProposalValidityDays())
                .build();
    }

    @Override
    @Transactional
    @WithSpan
    public void createNewProposal(ProposalDetailsDTO proposalDetailsDTO) {
        ProposalDTO proposal = buildAndSaveNewProposal(proposalDetailsDTO);
        kafkaMessages.sendNewKafkaEvent(proposal);
    }

    @Override
    @Transactional
    @WithSpan
    public void removeProposal(long id) {
        proposalRepository.deleteById(id);
    }

    @Transactional
    public ProposalDTO buildAndSaveNewProposal(ProposalDetailsDTO proposalDetailsDTO){
        try {
            ProposalEntity proposal = getProposalEntity(proposalDetailsDTO);

            proposalRepository.persist(proposal);

            return ProposalDTO.builder()
                    .proposalId(proposal.getId())
                    .priceTonne(proposal.getPriceTonne())
                    .customer(proposal.getCustomer())
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

    }

    private ProposalEntity getProposalEntity(ProposalDetailsDTO proposalDetailsDTO) {
        ProposalEntity proposal = new ProposalEntity();
        proposal.setCreated(new Date());
        proposal.setProposalValidityDays(proposalDetailsDTO.getProposalValidityDays());
        proposal.setCustomer(proposalDetailsDTO.getCustomer());
        proposal.setTonnes(proposalDetailsDTO.getTonnes());
        proposal.setCountry(proposalDetailsDTO.getCountry());
        proposal.setPriceTonne(proposalDetailsDTO.getPriceTonne());
        proposal.setTonnes(proposalDetailsDTO.getTonnes());
        return proposal;
    }
}
