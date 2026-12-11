package ch.heigvd.amt.festival;

import ch.heigvd.amt.remote.Encyclopedia;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** La page d'un artiste, avec la biographie que tient l'encyclopédie. */
@Path("/artists/{id}")
@RequestScoped
public class ArtistResource {

    @PersistenceContext
    EntityManager em;

    @Inject
    Encyclopedia encyclopedia;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public ArtistPage page(@PathParam("id") long id) {
        Artist artist = em.find(Artist.class, id);
        return new ArtistPage(artist.getName(), encyclopedia.biography(artist.getName()));
    }
}
