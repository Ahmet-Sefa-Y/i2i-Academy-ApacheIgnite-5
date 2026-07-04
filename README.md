# Apache Ignite Subscriber Usage Simulation

This project demonstrates a simple Apache Ignite 3 application using the Java Thin Client API.

## Technologies Used

- Java 21
- Apache Ignite 3.1.0
- Docker and Docker Compose
- Maven

## Project Overview

The application connects to a locally running Apache Ignite node through the Thin Client API.

It creates a `Subscriber` table containing:

- customerId
- dataUsage
- smsUsage
- callUsage

At each execution, the application clears the table, inserts five subscribers with baseline usage values, generates random usage values, updates the records, and prints the final subscriber usage data to the console.

## How to Run

1. Start Apache Ignite with Docker:

```bash
docker compose up -d
```

2. Initialize the cluster through the Ignite CLI:

```bash
cluster init --name=ignite-cluster
```

3. Run `ApacheIgniteApplication` from IntelliJ IDEA.

## Project Structure

```text
src/main/java/com/i2i/ignite/
├── Subscriber.java
└── ApacheIgniteApplication.java
```