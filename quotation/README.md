# Quotation Microservice

```text
org/br/mining/
├── client/      # Retrieves information from external sources (e.g. REST APIs)
├── dto/         # Data Transfer Objects used to transfer data between processes
├── entity/      # Classes representing database tables
├── message/     # Sends messages to Apache Kafka
├── repository/  # Provides database access (extends a Panache repository)
├── scheduler/   # Runs scheduled tasks (e.g. every 5 minutes)
└── service/     # Contains the application's business logic
```



## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Postgres DB

From the `quotation` directory, set `POSTGRES_PASSWORD` in your environment to
the password configured for the quotation datasource, then start PostgreSQL:

```shell
docker compose up -d postgres

docker compose exec broker /bin/sh

/opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic quotation --partitions 1 --replication-factor 1

```

The container creates the `quotationdb` database on port 5432. No named volume
is configured, so data is not reused when the container is recreated.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/quotation-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.
