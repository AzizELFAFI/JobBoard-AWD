package com.awd.candidat.messaging;


import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class JobQueue {
    static final String NAME = "jobQueue";

    @Bean
    Queue availableJobsQueue() {
        return new Queue(NAME, true);
    }
}
