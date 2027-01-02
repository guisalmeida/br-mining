package org.br.mining.service;

import org.br.mining.dto.ProposalDetailsDTO;

import java.util.List;

public interface ProposalService {
    ProposalDetailsDTO findFullProposal(long id);

    List<ProposalDetailsDTO> findAllProposals();

    void createNewProposal(ProposalDetailsDTO proposalDetailsDTO);

    void removeProposal(long id);
}
