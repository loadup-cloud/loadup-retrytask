package com.github.loadup.retrytask.notify.mq;

import com.github.loadup.retrytask.facade.model.RetryTask;
import com.github.loadup.retrytask.notify.api.RetryTaskNotifier;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * An implementation of {@link RetryTaskNotifier} that sends a message to a message queue.
 */
@Component("mqRetryTaskNotifier")
public class MqRetryTaskNotifier implements RetryTaskNotifier {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public MqRetryTaskNotifier(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void notify(RetryTask task) {
        // This should be configurable
        String exchange = "retrytask.exchange";
        String routingKey = "retrytask.failed";
        rabbitTemplate.convertAndSend(exchange, routingKey, task);
    }

    @Override
    public String getType() {
        return "mq";
    }
}
