package ch.heigvd.amt.observability;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

/** Les personnes, lues et écrites dans la base. */
@ApplicationScoped
public class PersonService {

    private static final List<String> FIRST_NAMES = List.of("Ada", "Grace", "Alan", "Linus");
    private static final List<String> LAST_NAMES = List.of("Lovelace", "Hopper", "Turing", "Torvalds");

    @PersistenceContext
    EntityManager em;

    @Transactional
    public Person createRandom() {
        Person person = new Person();
        person.firstName = pick(FIRST_NAMES);
        person.lastName = pick(LAST_NAMES);
        em.persist(person);
        return person;
    }

    @Transactional
    public Optional<Person> find(long id) {
        return Optional.ofNullable(em.find(Person.class, id));
    }

    private static String pick(List<String> names) {
        return names.get(ThreadLocalRandom.current().nextInt(names.size()));
    }
}
