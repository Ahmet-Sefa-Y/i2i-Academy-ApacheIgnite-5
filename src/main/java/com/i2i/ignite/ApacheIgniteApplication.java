package com.i2i.ignite;

import org.apache.ignite.client.IgniteClient;
import org.apache.ignite.sql.ResultSet;
import org.apache.ignite.sql.SqlRow;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class ApacheIgniteApplication {

    public static void main(String[] args) {
        try (IgniteClient client = IgniteClient.builder()
                .addresses("127.0.0.1:10800")
                .build()) {

            System.out.println("Connected to Apache Ignite.");

            createSubscriberTable(client);
            clearSubscriberTable(client);

            List<Subscriber> initialSubscribers = createInitialSubscribers();
            insertInitialSubscribers(client, initialSubscribers);

            System.out.println("\n5 subscribers were inserted with baseline usage values.");

            List<Subscriber> updatedSubscribers = retrieveAndSimulateUsage(client);
            updateSubscribers(client, updatedSubscribers);

            printFinalSubscribers(client);
        }
    }

    private static void createSubscriberTable(IgniteClient client) {
        String createTableQuery = """
                CREATE TABLE IF NOT EXISTS Subscriber (
                    customer_id VARCHAR PRIMARY KEY,
                    data_usage DOUBLE,
                    sms_usage INT,
                    call_usage INT
                )
                """;

        client.sql().execute(null, createTableQuery);
    }

    private static void clearSubscriberTable(IgniteClient client) {
        client.sql().execute(null, "DELETE FROM Subscriber");
        System.out.println("Subscriber table was cleared.");
    }

    private static List<Subscriber> createInitialSubscribers() {
        return List.of(
                new Subscriber("C001", 0.0, 0, 0),
                new Subscriber("C002", 0.0, 0, 0),
                new Subscriber("C003", 0.0, 0, 0),
                new Subscriber("C004", 0.0, 0, 0),
                new Subscriber("C005", 0.0, 0, 0)
        );
    }

    private static void insertInitialSubscribers(IgniteClient client, List<Subscriber> subscribers) {
        for (Subscriber subscriber : subscribers) {
            String insertQuery = String.format(
                    Locale.US,
                    """
                    INSERT INTO Subscriber (customer_id, data_usage, sms_usage, call_usage)
                    VALUES ('%s', %.2f, %d, %d)
                    """,
                    subscriber.getCustomerId(),
                    subscriber.getDataUsage(),
                    subscriber.getSmsUsage(),
                    subscriber.getCallUsage()
            );

            client.sql().execute(null, insertQuery);
        }
    }

    private static List<Subscriber> retrieveAndSimulateUsage(IgniteClient client) {
        List<Subscriber> updatedSubscribers = new ArrayList<>();
        Random random = new Random();

        String selectQuery = """
                SELECT customer_id, data_usage, sms_usage, call_usage
                FROM Subscriber
                ORDER BY customer_id
                """;

        try (ResultSet<SqlRow> resultSet = client.sql().execute(null, selectQuery)) {
            while (resultSet.hasNext()) {
                SqlRow row = resultSet.next();

                Subscriber subscriber = new Subscriber(
                        row.stringValue(0),
                        row.doubleValue(1),
                        row.intValue(2),
                        row.intValue(3)
                );

                double randomDataUsage = 100 + random.nextDouble() * 900;
                int randomSmsUsage = 1 + random.nextInt(50);
                int randomCallUsage = 1 + random.nextInt(120);

                subscriber.addUsage(randomDataUsage, randomSmsUsage, randomCallUsage);
                updatedSubscribers.add(subscriber);
            }
        }

        System.out.println("Usage simulation was completed.");
        return updatedSubscribers;
    }

    private static void updateSubscribers(IgniteClient client, List<Subscriber> subscribers) {
        for (Subscriber subscriber : subscribers) {
            String updateQuery = String.format(
                    Locale.US,
                    """
                    UPDATE Subscriber
                    SET data_usage = %.2f,
                        sms_usage = %d,
                        call_usage = %d
                    WHERE customer_id = '%s'
                    """,
                    subscriber.getDataUsage(),
                    subscriber.getSmsUsage(),
                    subscriber.getCallUsage(),
                    subscriber.getCustomerId()
            );

            client.sql().execute(null, updateQuery);
        }
    }

    private static void printFinalSubscribers(IgniteClient client) {
        String selectQuery = """
                SELECT customer_id, data_usage, sms_usage, call_usage
                FROM Subscriber
                ORDER BY customer_id
                """;

        System.out.println("\n--- Final Subscriber Usage ---");

        try (ResultSet<SqlRow> resultSet = client.sql().execute(null, selectQuery)) {
            while (resultSet.hasNext()) {
                SqlRow row = resultSet.next();

                Subscriber subscriber = new Subscriber(
                        row.stringValue(0),
                        row.doubleValue(1),
                        row.intValue(2),
                        row.intValue(3)
                );

                System.out.println(subscriber);
            }
        }
    }
}