package ru.edu.pr08;

import java.util.HashMap;
import java.util.Map;

public class ClientRepository {
    private final Map<String, Client> data = new HashMap<>();

    public void save(Client client) {
        if (data.putIfAbsent(client.inn(), client) != null) {
            throw new IllegalArgumentException("Дубликат ИНН " + client.inn());
        }
    }

    public Client findByInn(String inn) {
        return data.get(inn);
    }
}
