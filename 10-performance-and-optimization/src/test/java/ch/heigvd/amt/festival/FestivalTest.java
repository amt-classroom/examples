package ch.heigvd.amt.festival;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import ch.heigvd.amt.Postgres;
import io.helidon.microprofile.testing.junit5.HelidonTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;

/**
 * Ce que chaque point d'accès répond. Ces tests ne mesurent aucune durée : ils restent verts
 * avant et après une optimisation, et rouges si elle change une réponse.
 */
@ExtendWith(Postgres.class)
@HelidonTest
class FestivalTest {

    /** Un billet tel que le JSON le décrit. */
    record Bought(long id, long concertId, String buyer) {
    }

    @Inject
    WebTarget target;

    @Test
    void aBuyerHasFourTickets() {
        List<Bought> tickets = target.path("/tickets").queryParam("buyer", "buyer42@example.com")
            .request().get(new GenericType<>() { });

        assertEquals(List.of(42L, 500_042L, 1_000_042L, 1_500_042L),
            tickets.stream().map(Bought::id).sorted().toList());
    }

    @Test
    void aStageHasAThousandConcertsInOrder() {
        List<Slot> programme = target.path("/stages/1/programme")
            .request().get(new GenericType<>() { });

        assertEquals(1000, programme.size());
        assertEquals(new Slot("2027-07-01T22:00", "Artist 10"), programme.get(0));
        assertEquals(new Slot("2027-07-02T08:00", "Artist 20"), programme.get(1));
    }

    @Test
    void anArtistPageCarriesTheBiography() {
        ArtistPage page = target.path("/artists/7").request().get(ArtistPage.class);

        assertEquals(new ArtistPage("Artist 7", "Artist 7 has played on every stage of the festival."), page);
    }

    @Test
    void ticketsOfAConcertAreNumberedInOrder() {
        int first = target.path("/sales/9").request().post(null, Integer.class);
        int second = target.path("/sales/9").request().post(null, Integer.class);

        assertEquals(first + 1, second);
    }
}
