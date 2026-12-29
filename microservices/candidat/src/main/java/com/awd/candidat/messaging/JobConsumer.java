package com.awd.candidat.messaging;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "jobboard.rabbit.enabled", matchIfMissing = true)
class JobConsumer {
    private static final Logger log = LoggerFactory.getLogger(JobConsumer.class);

    @RabbitListener(queues = JobQueue.NAME)
    public void receive(String message) {
        log.info("NOUVELLE NOTIFICATION · {}", message);
    }
}
