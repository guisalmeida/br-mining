package org.br.mining.service;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.br.mining.client.ProposalRestClient;
import org.br.mining.dto.ProposalDetailsDTO;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

@ApplicationScoped
public class ProposalServiceImpl implements ProposalService {

    @Inject
    @RestClient
    ProposalRestClient proposalRestClient;

    @Override
    @WithSpan
    public ProposalDetailsDTO getProposalDetailsById(long proposalId) {
        return proposalRestClient.getProposalDetailsById(proposalId);
    }

    @Override
    @WithSpan
    public Response createProposal(ProposalDetailsDTO proposalDetails) {
        return proposalRestClient.createProposal(proposalDetails);
    }

    @Override
    @WithSpan
    public List<ProposalDetailsDTO> getAllProposals() {
        return proposalRestClient.getAllProposals();
    }

    @Override
    @WithSpan
    public Response removeProposal(Long Id) {
        return proposalRestClient.deleteProposal(Id);
    }
}
