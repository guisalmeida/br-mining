## Local infrastructure

From the repository root:

### Start keycloak
```shell
docker run -p 127.0.0.1:8080:8080 \
  -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin \
  -v keycloak-data:/opt/keycloak/data \
  quay.io/keycloak/keycloak:26.8.2 start-dev
```

Then go to `localhost:8080` and create the Quarkus realm using `quarkus-realm.json`

Roles:
- Manager
- Proposal-customer


### Start other services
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
| quotation | 8082 | produces `quotation` (only when the price is higher than the last one) |
| proposal  | 8091 | produces `proposal`                                                    |
| report    | 8081 | consumes `quotation` and `proposal`, reading from the beginning        |

### Start Jaeger
```bash
docker run -d --name jaeger -p 16686:16686 -p 4317:4317 -p 4318:4318 jaegertracing/all-in-one:latest
```

Then go to `localhost:16686` and select the `quarkus` service to see the traces.

## Libs (Related Guides)

- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- Apache Kafka Streams ([guide](https://quarkus.io/guides/kafka-streams)): Implement stream processing applications based on Apache Kafka
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)

[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)
