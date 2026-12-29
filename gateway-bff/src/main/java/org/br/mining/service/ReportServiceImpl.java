package org.br.mining.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.br.mining.client.ReportRestClient;
import org.br.mining.dto.OpportunityDTO;
import org.br.mining.utils.CSVHelper;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.io.ByteArrayInputStream;
import java.util.List;

@ApplicationScoped
public class ReportServiceImpl implements ReportService {

    @Inject
    @RestClient
    ReportRestClient reportRestClient;

    @Override
    public List<OpportunityDTO> getOpportunityData() {
        return reportRestClient.requestOpportunityData();
    }

    @Override
    public ByteArrayInputStream generateCSVOpportunityReport() {
        return CSVHelper.generateOpportunitiesToCSV(this.getOpportunityData());
    }
}
