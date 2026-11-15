package org.br.mining.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import org.br.mining.dto.CurrencyPriceDTO;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Path;

import java.util.Map;

@Path("/last")
@RegisterRestClient
@ApplicationScoped
public interface CurrentPriceClient {

    @GET
    @Path("/{pair}")
    Map<String, CurrencyPriceDTO> getPriceByPair(@PathParam("pair") String pair);
}
