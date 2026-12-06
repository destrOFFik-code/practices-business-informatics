package ru.edu.pr12;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SelfCheck {
    public static void main(String[] args) {
        NotificationService service = Main.createService();
        String token = "0123456789abcdef".repeat(2) + "ABCD1234";

        checkRequest(service, "обычный EMAIL", ChannelType.EMAIL, "user@example.com", true);
        checkRequest(service, "EMAIL без получателя", ChannelType.EMAIL, "", false);
        checkRequest(service, "EMAIL без точки в домене", ChannelType.EMAIL, "user@example", false);
        checkRequest(service, "EMAIL с двумя @", ChannelType.EMAIL, "user@@example.com", false);
        checkRequest(service, "SMS с 10 цифрами", ChannelType.SMS, "+1234567890", true);
        checkRequest(service, "SMS с 14 цифрами", ChannelType.SMS, "+12345678901234", true);
        checkRequest(service, "SMS с 9 цифрами", ChannelType.SMS, "+123456789", false);
        checkRequest(service, "SMS с 15 цифрами", ChannelType.SMS, "+123456789012345", false);
        checkRequest(service, "SMS с буквой", ChannelType.SMS, "+123456789A", false);
        checkRequest(service, "SMS без плюса", ChannelType.SMS, "123456789012", false);
        checkRequest(service, "внутренний получатель", ChannelType.INTERNAL, "u-100", true);
        checkRequest(service, "пустой внутренний получатель", ChannelType.INTERNAL, " ", false);
        checkRequest(service, "PUSH-токен из 39 символов", ChannelType.PUSH, token.substring(1), false);
        checkRequest(service, "PUSH-токен из 40 символов", ChannelType.PUSH, token, true);
        checkRequest(service, "PUSH-токен из 41 символа", ChannelType.PUSH, token + "f", false);
        checkRequest(service, "PUSH-токен с неразрешённым символом", ChannelType.PUSH,
                token.substring(1) + "z", false);
        checkRequest(service, "отсутствующий PUSH-токен", ChannelType.PUSH, null, false);
        checkRequest(service, "повторное PUSH-уведомление", ChannelType.PUSH, token, true);

        check("запрос отсутствует", !service.notify(null).success());
        check("тип канала отсутствует", !service.notify(new NotificationRequest(null, "u-100", "Hi")).success());
        check("сообщение отсутствует",
                !service.notify(new NotificationRequest(ChannelType.INTERNAL, "u-100", null)).success());
        check("сообщение из пробелов",
                !service.notify(new NotificationRequest(ChannelType.INTERNAL, "u-100", "   ")).success());
        check("сообщение длиннее 45 символов допустимо в варианте 7",
                service.notify(new NotificationRequest(ChannelType.INTERNAL, "u-100", "a".repeat(46))).success());

        checkInjectedChannel();
        System.out.println("PASS — все проверки пройдены");
    }

    private static void checkInjectedChannel() {
        List<NotificationRequest> sent = new ArrayList<>();
        NotificationChannel testChannel = new NotificationChannel() {
            @Override
            public boolean supports(NotificationRequest request) {
                return "test".equals(request.recipient());
            }

            @Override
            public NotificationResult send(NotificationRequest request) {
                sent.add(request);
                return new NotificationResult(true, "Тестовый канал");
            }
        };
        ChannelFactory factory = new ChannelFactory(Map.of(ChannelType.EMAIL, () -> testChannel));
        check("фабрика возвращает зарегистрированную стратегию без отправки",
                factory.get(ChannelType.EMAIL) == testChannel && sent.isEmpty());

        NotificationService service = new NotificationService(factory);
        NotificationRequest request = new NotificationRequest(ChannelType.EMAIL, "test", "Hi");
        NotificationResult result = service.notify(request);
        check("сервис передаёт исходный запрос внедрённой стратегии",
                result.success() && result.details().equals("Тестовый канал") && sent.equals(List.of(request)));
        check("неподходящий адресат не вызывает send",
                !service.notify(new NotificationRequest(ChannelType.EMAIL, "invalid", "Hi")).success()
                        && sent.size() == 1);
        result = service.notify(new NotificationRequest(ChannelType.SMS, "+1234567890", "Hi"));
        check("незарегистрированный канал даёт контролируемый отказ",
                !result.success() && result.details().contains("не зарегистрирован") && sent.size() == 1);
    }

    private static void checkRequest(NotificationService service, String name, ChannelType type,
                                     String recipient, boolean expected) {
        NotificationResult result = service.notify(new NotificationRequest(type, recipient, "Hi"));
        check(name, result.success() == expected);
    }

    private static void check(String name, boolean passed) {
        if (!passed) {
            throw new AssertionError(name);
        }
        System.out.println("PASS — " + name);
    }
}
