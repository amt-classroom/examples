package ch.heigvd.amt.festival;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Le billet d'un acheteur pour un concert. */
@Entity
public class Ticket {

    @Id
    private long id;

    @Column(name = "concert_id")
    private long concertId;

    private String buyer;

    public long getId() {
        return id;
    }

    public long getConcertId() {
        return concertId;
    }

    public String getBuyer() {
        return buyer;
    }
}
