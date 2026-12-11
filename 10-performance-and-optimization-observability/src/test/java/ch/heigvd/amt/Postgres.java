package ch.heigvd.amt;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * La base PostgreSQL 18 des tests, démarrée dans un conteneur et créée par le script de db/,
 * comme celle de compose.yaml.
 *
 * <p>Un test déclare {@code @ExtendWith(Postgres.class)} avant {@code @HelidonTest} : le
 * conteneur démarre avant Helidon, dont la configuration pointe alors sur lui.
 */
public final class Postgres implements BeforeAllCallback {

    private static final PostgreSQLContainer CONTAINER = new PostgreSQLContainer("postgres:18-alpine")
        .withDatabaseName("festival")
        .withUsername("postgres")
        .withPassword("postgres");

    static {
        CONTAINER.start(); // arrêté par Testcontainers à la fin de la JVM
        try (Connection connection = DriverManager.getConnection(CONTAINER.getJdbcUrl(), "postgres", "postgres");
                Statement statement = connection.createStatement()) {
            statement.execute(Files.readString(Path.of("db/1-schema.sql")));
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
        // Le pilote d'OpenTelemetry reconnaît son préfixe, puis passe la main à celui de PostgreSQL.
        System.setProperty("javax.sql.DataSource.festival.jdbcUrl",
            CONTAINER.getJdbcUrl().replace("jdbc:", "jdbc:otel:"));
    }

    private Postgres() {
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        // Le bloc static a déjà tout démarré.
    }
}
