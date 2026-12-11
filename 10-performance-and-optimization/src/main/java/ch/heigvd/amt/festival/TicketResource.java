package ch.heigvd.amt.festival;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/** Les billets d'un acheteur. */
@Path("/tickets")
@RequestScoped
public class TicketResource {

    @PersistenceContext
    EntityManager em;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<Ticket> boughtBy(@QueryParam("buyer") String buyer) {
        return em.createQuery("SELECT t FROM Ticket t WHERE t.buyer = :buyer", Ticket.class)
            .setParameter("buyer", buyer)
            .getResultList();
    }
}
