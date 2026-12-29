package com.awd.job.messaging;


import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@EnableScheduling
@ConditionalOnProperty(name = "jobboard.rabbit.enabled", matchIfMissing = true)
class JobPublisher {
    private static final Logger log = LoggerFactory.getLogger(JobPublisher.class);
    private final JdbcTemplate database;
    private final RabbitTemplate rabbit;

    JobPublisher(JdbcTemplate database, RabbitTemplate rabbit) {
        this.database = database;
        this.rabbit = rabbit;
    }

    record Event(String id, String body) {}

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void publishNext() {
        var pending = database.query("""
                SELECT id, body FROM job_outbox
                ORDER BY created_at, id LIMIT 1 FOR UPDATE SKIP LOCKED
                """, (row, index) -> new Event(row.getString("id"), row.getString("body")));
        if (pending.isEmpty()) return;

        Event event = pending.get(0);
        var correlation = new CorrelationData(event.id());
        try {
            rabbit.convertAndSend("", JobQueue.NAME, event.body(), message -> {
                message.getMessageProperties().setMessageId(event.id());
                return message;
            }, correlation);
            var confirmation = correlation.getFuture().get(3, TimeUnit.SECONDS);
            if (!confirmation.isAck() || correlation.getReturned() != null) {
                log.warn("Événement {} en attente de livraison", event.id());
                return;
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return;
        } catch (Exception exception) {
            log.warn("Événement {} conservé pour réessai : {}", event.id(), exception.getMessage());
            return;
        }
        database.update("DELETE FROM job_outbox WHERE id = ?", event.id());
        log.info("Notification publiée : {}", event.body());
    }
}
