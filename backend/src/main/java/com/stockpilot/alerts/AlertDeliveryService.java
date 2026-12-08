package com.stockpilot.alerts;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AlertDeliveryService {
    private static final Logger logger = LoggerFactory.getLogger(AlertDeliveryService.class);
    private final AlertEventPublisher publisher;
    private final NotificationPreferenceRepository preferences;
    private final ObjectProvider<JavaMailSender> mailSenders;
    private final String senderAddress;

    public AlertDeliveryService(AlertEventPublisher publisher, NotificationPreferenceRepository preferences,
                                ObjectProvider<JavaMailSender> mailSenders,
                                @Value("${stockpilot.mail.from:no-reply@stockpilot.local}") String senderAddress) {
        this.publisher = publisher;
        this.preferences = preferences;
        this.mailSenders = mailSenders;
        this.senderAddress = senderAddress;
    }

    public void deliver(AlertResponse alert) {
        publisher.publish(alert);
        NotificationPreference preference = preferences.findFirstByOrderByIdAsc().orElse(null);
        if (preference == null || !preference.isEmailEnabled()) return;
        JavaMailSender mailSender = mailSenders.getIfAvailable();
        if (mailSender == null) {
            logger.warn("Email alert {} was not delivered because SMTP is not configured.", alert.id());
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(preference.getEmailAddress());
        message.setSubject("StockPilot portfolio alert · " + alert.ticker());
        message.setText(alert.message() + "\n\nStockPilot provides educational insights only and is not financial advice.");
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            logger.warn("Email alert {} could not be delivered: {}", alert.id(), exception.getMessage());
        }
    }
}
