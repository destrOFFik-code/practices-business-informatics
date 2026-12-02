package ru.edu.pr08;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

public class SelfCheck {
    public static void main(String[] args) throws IOException {
        ClientRepository sampleRepository = new ClientRepository();
        ImportResult sample = new ClientImporter(sampleRepository).importFile(Path.of("data", "sample.csv"));
        verify(sample.accepted() == 2 && sample.rejected() == 2
                        && sampleRepository.findByInn("7701234567") != null
                        && sampleRepository.findByInn("781234567890") != null,
                "открытый пример: два принятых клиента и две ошибки");

        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(repository);
        Path checksFile = Path.of("data", "checks.csv");
        ImportResult checked = importer.importFile(checksFile);
        verify(checked.accepted() == 4 && checked.rejected() == 10, "собственный CSV: итоги импорта");
        verify(checked.errors().equals(List.of(
                new ImportError(4, "Название клиента должно содержать не больше 40 символов"),
                new ImportError(5, "Название клиента обязательно"),
                new ImportError(6, "Дубликат ИНН 0123456789"),
                new ImportError(7, "ИНН должен содержать 10 или 12 цифр"),
                new ImportError(8, "Email должен содержать один @ и непустые части слева и справа"),
                new ImportError(9, "Email должен содержать один @ и непустые части слева и справа"),
                new ImportError(10, "Email должен содержать один @ и непустые части слева и справа"),
                new ImportError(11, "Ожидалось 3 поля через ';', получено 2"),
                new ImportError(12, "Пустая строка"),
                new ImportError(14, "Email должен содержать один @ и непустые части слева и справа")
        )), "точные номера и причины всех десяти ошибок");
        verify(repository.findByInn("0123456789").name().equals("А"),
                "односимвольное название принято, первая карточка с ведущим нулём сохранена");
        verify(repository.findByInn("012345678901").name().equals("Н".repeat(40)),
                "название из 40 символов после удаления крайних пробелов принято");
        verify(repository.findByInn("1234567890").name().equals("Восстановленная запись")
                        && repository.findByInn("123456789012").email().equals("last@example.org"),
                "ошибочные записи не резервируют ИНН, импорт продолжается");
        ImportResult repeated = importer.importFile(checksFile);
        verify(repeated.accepted() == 0 && repeated.rejected() == 14,
                "повтор файла учитывает карточки, которые уже сохранены");

        checkFileErrors(importer, repository);
        System.out.println("PASS");
    }

    private static void checkFileErrors(ClientImporter importer, ClientRepository repository) throws IOException {
        Path file = Files.createTempFile("clients-check", ".csv");
        try {
            Files.writeString(file, "wrong;name;email\n0000000000;Имя;ok@example.org\n");
            try {
                importer.importFile(file);
                throw new AssertionError("Ожидалась ошибка заголовка");
            } catch (IOException ex) {
                verify(ex.getMessage().contains("Ожидался заголовок")
                                && repository.findByInn("0000000000") == null,
                        "неверный заголовок останавливает импорт");
            }

            Files.writeString(file, "\uFEFFinn;name;email\n");
            ImportResult empty = importer.importFile(file);
            verify(empty.accepted() == 0 && empty.rejected() == 0, "файл с BOM и одним заголовком");
        } finally {
            Files.deleteIfExists(file);
        }

        try {
            importer.importFile(file);
            throw new AssertionError("Ожидалась ошибка открытия");
        } catch (NoSuchFileException ex) {
            verify(file.toString().equals(ex.getFile()), "отсутствующий файл останавливает импорт");
        }
    }

    private static void verify(boolean condition, String title) {
        if (!condition) {
            throw new AssertionError(title);
        }
        System.out.println("OK — " + title);
    }
}
