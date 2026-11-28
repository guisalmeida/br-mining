## Local infrastructure

From the repository root:

```bash
docker compose up -d
```

- PostgreSQL on `localhost:5432` with the `quotationdb`, `proposaldb` and `reportdb` databases
  (created by `docker/postgres/init-databases.sql`).
- Kafka broker on `localhost:9092` with the `quotation` and `proposal` topics
  (created by the one-shot `kafka-init` service).

No volumes are configured, so `docker compose down` removes the databases and the topics.

| Service   | Port | Kafka                                                                  |
|-----------|------|------------------------------------------------------------------------|
| quotation | 8080 | produces `quotation` (only when the price is higher than the last one) |
| proposal  | 8091 | produces `proposal`                                                    |
| report    | 8081 | consumes `quotation` and `proposal`, reading from the beginning        |

### Kafka Conduktor Console

spin up docker container (br-mining):

```bash
curl -fL https://releases.conduktor.io/quick-start | docker compose -f - up
```

Access: http://localhost:8080

## New Quarkus app

Go: https://code.quarkus.io/

## Libs (Related Guides)

- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- Apache Kafka Streams ([guide](https://quarkus.io/guides/kafka-streams)): Implement stream processing applications based on Apache Kafka
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)

[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)
