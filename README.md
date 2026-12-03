# PostgreSQL sharding demo

## v1: Application-level sharding

The `v1` Git tag marks the application-level sharding demo. To revisit it, run `git switch --detach v1`.

The application routes each user to one of two PostgreSQL instances using `id % 2`: even IDs go to shard 0 (`localhost:5432`), and odd IDs go to shard 1 (`localhost:5433`). Flyway applies the same migrations to both databases at startup. Both databases reset when their containers stop.

```sh
docker compose up -d --wait
./mvnw spring-boot:run
```

Create users with positive IDs, then fetch each by ID:

```sh
curl -i http://localhost:8080/users -H 'Content-Type: application/json' -d '{"id":2,"name":"Ada"}'
curl -i http://localhost:8080/users -H 'Content-Type: application/json' -d '{"id":3,"name":"Lin"}'
curl -i http://localhost:8080/users/2
curl -i http://localhost:8080/users/3
```

To see where each row landed:

```sh
docker compose exec postgres psql -U myuser -d mydatabase -c 'SELECT * FROM users;'
docker compose exec postgres-shard-1 psql -U myuser -d mydatabase -c 'SELECT * FROM users;'
```
