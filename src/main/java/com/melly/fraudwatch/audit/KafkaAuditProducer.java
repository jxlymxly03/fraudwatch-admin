package com.melly.fraudwatch.audit;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;

import com.melly.fraudwatch.model.User;

/**
 * Kafka producer for login/logout audit events.
 *
 * Fields in the message value:
 *   TYPE|timestamp|username|ip|suspicious
 *
 * Example:
 *   LOGIN_SUCCESS|2025-12-03T21:05:33.123-05:00|admin|203.0.113.42|true
 */
public class KafkaAuditProducer {

    private static final String LOGIN_TOPIC = "fraudwatch.audit.logins";

    private static final KafkaProducer<String, String> producer = buildProducer();

    private static KafkaProducer<String, String> buildProducer() {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");

        // serializers
        props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");

        // Aggressive timeouts so we don't hang login/logout requests
        props.put("acks", "0");                      // don't wait for broker acks
        props.put("retries", "0");                   // no automatic retries
        props.put("max.block.ms", "1000");           // 1 second max for metadata / send
        props.put("request.timeout.ms", "1000");     // 1 second broker-side timeout
        props.put("delivery.timeout.ms", "1200");    // slightly higher than request.timeout
        props.put("metadata.max.age.ms", "10000");   // refresh metadata every 10s
        props.put("connections.max.idle.ms", "10000");

        try {
            System.out.println("KafkaAuditProducer: Initializing KafkaProducer...");
            return new KafkaProducer<>(props);
        } catch (Exception e) {
            System.err.println("KafkaAuditProducer: Failed to initialize producer: " + e.getMessage());
            return null;
        }
    }

    private static String nowIso() {
        // 2025-12-03T21:05:33.123-05:00
        return OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    /**
     * Internal helper that works with a raw username instead of a User.
     */
    private static void sendEvent(String type, String username, String ip, boolean suspicious) {
        if (producer == null) {
            return;
        }

        String timestamp = nowIso();
        String normalizedUsername =
                (username == null || username.trim().isEmpty()) ? "UNKNOWN" : username.trim();
        String normalizedIp = (ip == null || ip.isEmpty()) ? "UNKNOWN" : ip;
        String suspiciousStr = Boolean.toString(suspicious);

        // TYPE|timestamp|username|ip|suspicious
        String value = type + "|" + timestamp + "|" + normalizedUsername + "|" + normalizedIp + "|" + suspiciousStr;

        ProducerRecord<String, String> record =
                new ProducerRecord<>(LOGIN_TOPIC, normalizedUsername, value);

        try {
            // Async send; we don't wait for the result
            producer.send(record, (metadata, exception) -> {
                if (exception != null) {
                    System.err.println("KafkaAuditProducer: send failed: " + exception.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("KafkaAuditProducer: error during send: " + e.getMessage());
        }
    }

    /**
     * Public helper for successful logins.
     */
    public static void sendLoginSuccess(User user, String ip, boolean suspicious) {
        if (user == null) {
            return;
        }
        sendEvent("LOGIN_SUCCESS", user.getUsername(), ip, suspicious);
    }

    /**
     * Public helper for failed logins. We only know the attempted username.
     */
    public static void sendLoginFailure(String attemptedUsername, String ip, boolean suspicious) {
        sendEvent("LOGIN_FAILURE", attemptedUsername, ip, suspicious);
    }

    /**
     * Public helper for logouts.
     */
    public static void sendLogout(User user, String ip, boolean suspicious) {
        if (user == null) {
            return;
        }
        sendEvent("LOGOUT", user.getUsername(), ip, suspicious);
    }
}
