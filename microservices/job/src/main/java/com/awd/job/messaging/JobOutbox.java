package com.awd.job.messaging;


import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JobOutbox {
    private final JdbcTemplate database;

    public JobOutbox(JdbcTemplate database) {
        this.database = database;
    }

    public void enqueue(String jobName) {
        database.update("INSERT INTO job_outbox (id, body) VALUES (?, ?)",
                UUID.randomUUID().toString(), "Nouvelle offre disponible : " + jobName);
    }
}
