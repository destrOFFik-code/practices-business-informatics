package ru.edu.pr12;

import java.util.Map;
import java.util.function.Supplier;

public class ChannelFactory {
    private final Map<ChannelType, Supplier<NotificationChannel>> creators;

    public ChannelFactory(Map<ChannelType, Supplier<NotificationChannel>> creators) {
        this.creators = Map.copyOf(creators);
    }

    public NotificationChannel get(ChannelType type) {
        if (type == null) {
            throw new IllegalArgumentException("Тип канала не задан");
        }

        Supplier<NotificationChannel> creator = creators.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Канал " + type + " не зарегистрирован");
        }
        return creator.get();
    }
}
