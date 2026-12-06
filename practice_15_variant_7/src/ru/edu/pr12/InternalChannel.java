package ru.edu.pr12;

public class InternalChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest request) {
        return request != null && request.recipient() != null && !request.recipient().isBlank();
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) {
            return new NotificationResult(false, "Недопустимый внутренний получатель");
        }
        if (request.message() == null || request.message().isBlank()) {
            return new NotificationResult(false, "Пустое сообщение");
        }
        return new NotificationResult(true, "Отправлено через INTERNAL");
    }
}
