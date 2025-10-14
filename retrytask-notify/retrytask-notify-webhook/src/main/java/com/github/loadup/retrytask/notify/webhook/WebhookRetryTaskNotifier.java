package com.github.loadup.retrytask.notify.webhook;

import com.github.loadup.retrytask.facade.model.RetryTask;
import com.github.loadup.retrytask.notify.api.RetryTaskNotifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * An implementation of {@link RetryTaskNotifier} that sends a webhook notification.
 */
@Component("webhookRetryTaskNotifier")
public class WebhookRetryTaskNotifier implements RetryTaskNotifier {

    private final WebClient webClient;

    @Autowired
    public WebhookRetryTaskNotifier(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @Override
    public void notify(RetryTask task) {
        // This should be configurable
        String webhookUrl = "http://localhost:8080/webhook";
        webClient.post()
                .uri(webhookUrl)
                .bodyValue(task)
                .retrieve()
                .bodyToMono(Void.class)
                .subscribe();
    }

    @Override
    public String getType() {
        return "webhook";
    }
}
