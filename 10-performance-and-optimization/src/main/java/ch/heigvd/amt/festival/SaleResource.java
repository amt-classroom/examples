package ch.heigvd.amt.festival;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** La vente d'un billet, qui répond le numéro du billet vendu. */
@Path("/sales/{concert}")
@RequestScoped
public class SaleResource {

    @Inject
    BoxOffice boxOffice;

    @POST
    @Produces(MediaType.TEXT_PLAIN)
    public int sell(@PathParam("concert") long concert) {
        return boxOffice.sell(concert);
    }
}
