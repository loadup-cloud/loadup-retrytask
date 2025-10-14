package com.github.loadup.retrytask.notify.email;

import com.github.loadup.retrytask.facade.model.RetryTask;
import com.github.loadup.retrytask.notify.api.RetryTaskNotifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * An implementation of {@link RetryTaskNotifier} that sends an email notification.
 */
@Component("emailRetryTaskNotifier")
public class EmailRetryTaskNotifier implements RetryTaskNotifier {

    private final JavaMailSender mailSender;

    @Autowired
    public EmailRetryTaskNotifier(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void notify(RetryTask task) {
        // This should be configurable
        String to = "test@example.com";
        String subject = "Retry Task Failed: " + task.getBizType() + "/" + task.getBizId();
        String text = "The retry task with bizType=" + task.getBizType() + " and bizId=" + task.getBizId() + " has failed.";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    @Override
    public String getType() {
        return "email";
    }
}
