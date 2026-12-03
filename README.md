# PostgreSQL sharding demo

## Sharding with Citus

Spring connects to the Citus coordinator on `localhost:5432`. On startup, Flyway creates the `users` table and distributes it by `id`. Citus hashes the ID and routes queries to shards on two workers.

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

To see which workers hold the shards for IDs 2 and 3:

```sh
docker compose exec citus-coordinator psql -U myuser -d mydatabase -c "
SELECT sample.id, shards.shardid, shards.nodename
FROM (VALUES (2::bigint), (3::bigint)) AS sample(id)
JOIN citus_shards AS shards
  ON shards.shardid = get_shard_id_for_distribution_column('users', sample.id)
ORDER BY sample.id;"
```

All nodes use temporary storage. Use `docker compose down` to stop and reset the entire cluster. The Citus image is amd64, so Docker uses emulation on ARM.

## v1: Application-level sharding

The `v1` Git tag marks the original demo, where the application routed even and odd user IDs to separate PostgreSQL instances. To revisit it, run `git switch --detach v1`.
