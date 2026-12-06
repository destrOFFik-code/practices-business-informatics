package ru.edu.pr12;

import java.util.regex.Pattern;

public class SmsChannel implements NotificationChannel {
    private static final Pattern PHONE = Pattern.compile("\\+[0-9]{10,14}");

    @Override
    public boolean supports(NotificationRequest request) {
        return request != null && request.recipient() != null
                && PHONE.matcher(request.recipient().strip()).matches();
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) {
            return new NotificationResult(false, "Недопустимый номер телефона");
        }
        if (request.message() == null || request.message().isBlank()) {
            return new NotificationResult(false, "Пустое сообщение");
        }
        return new NotificationResult(true, "Отправлено через SMS");
    }
}
