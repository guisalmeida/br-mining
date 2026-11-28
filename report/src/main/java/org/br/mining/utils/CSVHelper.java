package org.br.mining.utils;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.br.mining.dto.OpportunityDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

public class CSVHelper {

    public static ByteArrayInputStream generateOpportunitiesToCSV(List<OpportunityDTO> opportunities) {
        final CSVFormat csvFormat = CSVFormat.DEFAULT.withHeader("Proposal ID", "Customer", "Price Tonne", "Best currency quote");

        try (
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                CSVPrinter csvPrinter = new CSVPrinter(new PrintWriter(outputStream), csvFormat);
        ) {
            for (OpportunityDTO opps : opportunities) {
                List<String> data = Arrays.asList(
                        String.valueOf(opps.getProposalId()),
                        opps.getCustomer(),
                        String.valueOf(opps.getPriceTonne()),
                        String.valueOf(opps.getLastCurrencyQuotation())
                );

                csvPrinter.printRecord(data);
            }

            csvPrinter.flush();

            return new ByteArrayInputStream(outputStream.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("Fail to import data to CSV file" + e.getMessage());
        }

    }
}
