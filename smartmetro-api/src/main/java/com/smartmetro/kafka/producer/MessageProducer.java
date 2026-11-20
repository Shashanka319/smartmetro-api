package com.smartmetro.kafka.producer;

import com.smartmetro.model.UserTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MessageProducer {

    private static final String TOPIC = "user-events";

    private final KafkaTemplate<String, UserTO> kafkaTemplate;

    public MessageProducer(KafkaTemplate<String, UserTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(UserTO user) {
        String key = user.getUserId() != null ? String.valueOf(user.getUserId()) : null;

        kafkaTemplate.send(TOPIC, key, user).whenComplete((result, exception) -> {
            if (exception != null) {
                log.error("Kafka send failed for userId={}", key, exception);
            } else {
                log.info("Message sent successfully to {} [partition={}, offset={}]",
                        TOPIC,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}