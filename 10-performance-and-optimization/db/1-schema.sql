-- Le schéma du festival. PostgreSQL exécute ce fichier à la création de la base.

CREATE TABLE artist (
    id   BIGINT PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE concert (
    id        BIGINT PRIMARY KEY,
    stage     INT NOT NULL,
    artist_id BIGINT NOT NULL REFERENCES artist,
    start     TIMESTAMP NOT NULL
);

CREATE TABLE ticket (
    id         BIGINT PRIMARY KEY,
    concert_id BIGINT NOT NULL REFERENCES concert,
    buyer      TEXT NOT NULL
);
