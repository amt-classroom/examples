package ch.heigvd.amt.festival;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Un artiste du festival. */
@Entity
public class Artist {

    @Id
    private long id;

    private String name;

    public String getName() {
        return name;
    }
}
