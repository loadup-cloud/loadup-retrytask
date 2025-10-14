package com.github.loadup.retrytask.notify.sms;

import com.github.loadup.retrytask.facade.model.RetryTask;
import com.github.loadup.retrytask.notify.api.RetryTaskNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * An implementation of {@link RetryTaskNotifier} that sends an SMS notification.
 */
@Component("smsRetryTaskNotifier")
public class SmsRetryTaskNotifier implements RetryTaskNotifier {

    private static final Logger logger = LoggerFactory.getLogger(SmsRetryTaskNotifier.class);

    @Override
    public void notify(RetryTask task) {
        // Integrate with an SMS service provider
        logger.warn("Sending SMS notification for failed task: bizType={}, bizId={}", task.getBizType(), task.getBizId());
    }

    @Override
    public String getType() {
        return "sms";
    }
}
