package ch.heigvd.amt.festival;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** Le programme d'une scène : ses concerts, dans l'ordre. */
@Path("/stages/{stage}/programme")
@RequestScoped
public class ProgrammeResource {

    @PersistenceContext
    EntityManager em;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public List<Slot> programme(@PathParam("stage") int stage) {
        List<Concert> concerts = em
            .createQuery("SELECT c FROM Concert c WHERE c.stage = :stage ORDER BY c.start", Concert.class)
            .setParameter("stage", stage)
            .getResultList();
        return concerts.stream()
            .map(concert -> new Slot(concert.getStart().toString(), concert.getArtist().getName()))
            .toList();
    }
}
