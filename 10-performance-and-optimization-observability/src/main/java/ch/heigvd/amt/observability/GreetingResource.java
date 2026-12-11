package ch.heigvd.amt.observability;

import java.util.logging.Logger;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.metrics.LongCounter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/** Trois points d'accès, pour produire des metrics, des logs et des traces. */
@Path("/hello")
@ApplicationScoped
public class GreetingResource {

    private static final Logger LOG = Logger.getLogger(GreetingResource.class.getName());

    private final PersonService people;
    private final LongCounter greetings;

    @Inject
    GreetingResource(PersonService people, OpenTelemetry telemetry) {
        this.people = people;
        this.greetings = telemetry.getMeter("greeting").counterBuilder("greetings").build();
    }

    @GET
    public String hello() {
        greetings.add(1);
        LOG.info("hello");
        return "Hello from Helidon";
    }

    @POST
    @Path("person")
    public String create() {
        return people.createRandom().toString();
    }

    @GET
    @Path("person/{id}")
    public String find(@PathParam("id") long id) {
        return people.find(id).orElseThrow(NotFoundException::new).toString();
    }
}
