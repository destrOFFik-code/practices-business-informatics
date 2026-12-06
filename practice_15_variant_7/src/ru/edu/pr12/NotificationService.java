package ru.edu.pr12;

import java.util.Objects;

public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        this.factory = Objects.requireNonNull(factory, "Фабрика каналов не задана");
    }

    public NotificationResult notify(NotificationRequest request) {
        if (request == null || request.type() == null) {
            return new NotificationResult(false, "Запрос или тип канала не задан");
        }
        if (request.message() == null || request.message().isBlank()) {
            return new NotificationResult(false, "Пустое сообщение");
        }

        NotificationChannel channel;
        try {
            channel = factory.get(request.type());
        } catch (IllegalArgumentException e) {
            return new NotificationResult(false, e.getMessage());
        }

        if (!channel.supports(request)) {
            return new NotificationResult(false, "Недопустимый получатель для канала " + request.type());
        }
        return channel.send(request);
    }
}
