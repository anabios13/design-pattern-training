package com.marketplace.orders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CustomerMailer {
    private final List<MailMessage> sent = new ArrayList<>();

    public void send(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("to is required");
        }
        sent.add(new MailMessage(to, subject, body));
    }

    public List<MailMessage> getSent() {
        return Collections.unmodifiableList(sent);
    }

    public void clear() {
        sent.clear();
    }

    public record MailMessage(String to, String subject, String body) {
    }
}
