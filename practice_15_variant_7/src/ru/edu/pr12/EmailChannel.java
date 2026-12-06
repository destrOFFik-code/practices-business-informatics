package ru.edu.pr12;

import java.util.regex.Pattern;

public class EmailChannel implements NotificationChannel {
    private static final Pattern ADDRESS = Pattern.compile("[^@\\s]+@[^@.\\s]+(?:\\.[^@.\\s]+)+");

    @Override
    public boolean supports(NotificationRequest request) {
        return request != null && request.recipient() != null
                && ADDRESS.matcher(request.recipient().strip()).matches();
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) {
            return new NotificationResult(false, "Недопустимый email-адрес");
        }
        if (request.message() == null || request.message().isBlank()) {
            return new NotificationResult(false, "Пустое сообщение");
        }
        return new NotificationResult(true, "Отправлено через EMAIL");
    }
}
