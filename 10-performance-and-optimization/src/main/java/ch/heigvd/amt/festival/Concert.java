package ch.heigvd.amt.festival;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Le concert d'un artiste sur une scène. */
@Entity
public class Concert {

    @Id
    private long id;

    private int stage;

    @ManyToOne(fetch = FetchType.LAZY)
    private Artist artist;

    private LocalDateTime start;

    public Artist getArtist() {
        return artist;
    }

    public LocalDateTime getStart() {
        return start;
    }
}
