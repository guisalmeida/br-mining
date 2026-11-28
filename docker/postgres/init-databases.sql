-- Runs once, on the first start of the postgres container (empty data directory).
-- One database per service; the names must match quarkus.datasource.jdbc.url
-- in each service's application.properties.
CREATE DATABASE quotationdb;
CREATE DATABASE proposaldb;
CREATE DATABASE reportdb;
