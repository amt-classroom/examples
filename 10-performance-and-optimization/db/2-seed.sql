-- Les données du festival : 10 000 artistes, un concert chacun sur l'une des 10 scènes, et
-- 2 millions de billets, 200 par concert et 4 par acheteur. Tout est calculé, donc identique
-- sur chaque machine.

INSERT INTO artist (id, name)
SELECT i, 'Artist ' || i
FROM generate_series(1, 10000) AS i;

INSERT INTO concert (id, stage, artist_id, start)
SELECT i, i % 10 + 1, i, TIMESTAMP '2027-07-01 12:00' + i * INTERVAL '1 hour'
FROM generate_series(1, 10000) AS i;

INSERT INTO ticket (id, concert_id, buyer)
SELECT i, (i - 1) / 200 + 1, 'buyer' || i % 500000 || '@example.com'
FROM generate_series(1, 2000000) AS i;

-- Les statistiques dont le planificateur a besoin pour choisir ses plans.
ANALYZE;
