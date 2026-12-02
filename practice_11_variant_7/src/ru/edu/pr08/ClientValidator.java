package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ClientValidator {
    public static final int MAX_NAME_LENGTH = 40;
    private static final Pattern INN = Pattern.compile("[0-9]{10}(?:[0-9]{2})?");

    public List<String> validate(ClientDraft draft) {
        List<String> errors = new ArrayList<>();
        if (draft.inn() == null || !INN.matcher(draft.inn()).matches()) {
            errors.add("ИНН должен содержать 10 или 12 цифр");
        }
        if (draft.name() == null || draft.name().isBlank()) {
            errors.add("Название клиента обязательно");
        } else if (draft.name().codePointCount(0, draft.name().length()) > MAX_NAME_LENGTH) {
            errors.add("Название клиента должно содержать не больше " + MAX_NAME_LENGTH + " символов");
        }
        if (!validEmail(draft.email())) {
            errors.add("Email должен содержать один @ и непустые части слева и справа");
        }
        return errors;
    }

    private boolean validEmail(String email) {
        if (email == null) {
            return false;
        }
        int at = email.indexOf('@');
        return at >= 0 && at == email.lastIndexOf('@')
                && !email.substring(0, at).isBlank() && !email.substring(at + 1).isBlank();
    }
}
