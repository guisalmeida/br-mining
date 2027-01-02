package org.br.mining.service;

import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.br.mining.dto.ProposalDetailsDTO;

import java.util.List;

public interface ProposalService {
    ProposalDetailsDTO getProposalDetailsById(@PathParam("id") long proposalId);

    Response createProposal(ProposalDetailsDTO proposalDetails);

    List<ProposalDetailsDTO> getAllProposals();

    Response removeProposal(Long Id);
}
