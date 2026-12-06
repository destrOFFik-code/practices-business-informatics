package ru.edu.pr12;

import java.util.regex.Pattern;

public class PushChannel implements NotificationChannel {
    private static final int TOKEN_LENGTH = 40;
    private static final Pattern TOKEN = Pattern.compile("[0-9a-fA-F]{" + TOKEN_LENGTH + "}");

    @Override
    public boolean supports(NotificationRequest request) {
        return request != null && request.recipient() != null
                && TOKEN.matcher(request.recipient().strip()).matches();
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) {
            return new NotificationResult(false,
                    "PUSH-токен должен содержать ровно " + TOKEN_LENGTH + " шестнадцатеричных символов");
        }
        if (request.message() == null || request.message().isBlank()) {
            return new NotificationResult(false, "Пустое сообщение");
        }
        return new NotificationResult(true, "Отправлено через PUSH");
    }
}
