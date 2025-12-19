import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Чтение данных из файла ===");

        // Путь к файлу, созданному в практической 19
        String filePath = "bonus_program_data/members.txt";

        // 1. Проверяем существование файла
        File file = new File(filePath);
        System.out.println("\n1. Проверка файла:");
        System.out.println("   Путь к файлу: " + file.getAbsolutePath());

        if (!file.exists()) {
            System.out.println("   ❌ Файл не найден!");
            System.out.println("   Создайте файл через практическую 19 или укажите правильный путь");
            return;
        }

        if (!file.isFile()) {
            System.out.println("   ❌ Это не файл!");
            return;
        }

        System.out.println("   ✅ Файл найден");
        System.out.println("   Размер файла: " + file.length() + " байт");

        // 2. Читаем файл
        List<String> fileContent = readFile(filePath);

        if (fileContent != null) {
            // 3. Обрабатываем данные
            processFileContent(fileContent);

            // 4. Анализируем данные
            analyzeMembersData(fileContent);
        }
    }

    // Чтение файла построчно
    private static List<String> readFile(String filePath) {
        System.out.println("\n2. Чтение файла:");

        List<String> lines = new ArrayList<>();

        // Используем try-with-resources для автоматического закрытия потоков
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            String line;
            int lineNumber = 0;

            System.out.println("   Начинаю чтение файла...");

            // Читаем файл построчно до конца (пока readLine() не вернёт null)
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                lines.add(line);

                // Выводим каждую 5-ю строку для демонстрации
                if (lineNumber % 5 == 0) {
                    System.out.println("   Строка " + lineNumber + ": " +
                            (line.length() > 50 ? line.substring(0, 50) + "..." : line));
                }
            }

            System.out.println("   ✅ Чтение файла завершено");
            System.out.println("   Прочитано строк: " + lineNumber);

        } catch (FileNotFoundException e) {
            System.out.println("   ❌ Файл не найден: " + e.getMessage());
            return null;
        } catch (IOException e) {
            System.out.println("   ❌ Ошибка ввода-вывода: " + e.getMessage());
            return null;
        }

        return lines;
    }

    // Обработка содержимого файла
    private static void processFileContent(List<String> lines) {
        System.out.println("\n3. Обработка содержимого файла:");
        System.out.println("   Всего строк в файле: " + lines.size());

        // Выводим содержимое файла с нумерацией строк
        System.out.println("\n   Содержимое файла:");
        System.out.println("   " + "=".repeat(60));

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);

            // Пропускаем пустые строки при выводе
            if (line.trim().isEmpty()) {
                System.out.println(String.format("   %3d: ", i + 1) + "[пустая строка]");
            } else {
                System.out.println(String.format("   %3d: ", i + 1) + line);
            }

            // Ограничиваем вывод, если строк слишком много
            if (i >= 50 && i < lines.size() - 5) {
                System.out.println("   ... (пропущено " + (lines.size() - 55) + " строк) ...");
                i = lines.size() - 6;
            }
        }

        System.out.println("   " + "=".repeat(60));
    }

    // Анализ данных участников
    private static void analyzeMembersData(List<String> lines) {
        System.out.println("\n4. Анализ данных участников:");

        List<BonusMember> members = new ArrayList<>();
        int totalMembers = 0;
        int totalPoints = 0;

        // Ищем строки с данными участников (содержат "ID:" и "баллов")
        for (String line : lines) {
            if (line.contains("ID:") && line.contains("баллов")) {
                try {
                    // Парсим строку вида: "1. Иван Иванов (ID: 1) - 1500 баллов"
                    String[] parts = line.split("\\. ", 2);
                    if (parts.length > 1) {
                        String data = parts[1];

                        // Извлекаем имя (до " (ID:")
                        int idIndex = data.indexOf(" (ID:");
                        if (idIndex > 0) {
                            String name = data.substring(0, idIndex);

                            // Извлекаем ID
                            int idEnd = data.indexOf(")", idIndex);
                            String idStr = data.substring(idIndex + 5, idEnd).trim();
                            int id = Integer.parseInt(idStr);

                            // Извлекаем баллы
                            int pointsIndex = data.indexOf(" - ", idEnd);
                            int pointsEnd = data.indexOf(" баллов", pointsIndex);
                            String pointsStr = data.substring(pointsIndex + 3, pointsEnd).trim();
                            int points = Integer.parseInt(pointsStr);

                            // Создаём объект участника
                            BonusMember member = new BonusMember(id, name, points);
                            members.add(member);

                            totalPoints += points;
                        }
                    }
                } catch (Exception e) {
                    // Игнорируем строки, которые не удалось распарсить
                }
            }
        }

        totalMembers = members.size();

        if (totalMembers > 0) {
            System.out.println("   Найдено участников: " + totalMembers);
            System.out.println("   Общее количество баллов: " + totalPoints);
            System.out.println("   Среднее количество баллов: " +
                    String.format("%.2f", totalPoints / (double) totalMembers));

            // Находим участника с максимальным количеством баллов
            BonusMember topMember = members.stream()
                    .max((m1, m2) -> Integer.compare(m1.getPoints(), m2.getPoints()))
                    .orElse(null);

            if (topMember != null) {
                System.out.println("   Лучший участник: " + topMember.getName() +
                        " (" + topMember.getPoints() + " баллов)");
            }

            // Выводим первых 3 участников
            System.out.println("\n   Первые 3 участника:");
            for (int i = 0; i < Math.min(3, members.size()); i++) {
                System.out.println("   " + (i + 1) + ". " + members.get(i));
            }
        } else {
            System.out.println("   ❌ Не удалось найти данные участников в файле");
        }

        // Ищем итоговую статистику в файле
        System.out.println("\n5. Итоговая статистика из файла:");
        boolean foundStats = false;

        for (int i = lines.size() - 1; i >= Math.max(0, lines.size() - 10); i--) {
            String line = lines.get(i);
            if (line.contains("ИТОГО:") || line.contains("Всего участников:") ||
                    line.contains("Общее количество баллов:")) {
                System.out.println("   " + line);
                foundStats = true;
            }
        }

        if (!foundStats) {
            System.out.println("   Статистика не найдена в файле");
        }

        System.out.println("\n✅ Анализ файла завершён!");
    }
}

// Класс для хранения данных участника
class BonusMember {
    private int id;
    private String name;
    private int points;

    public BonusMember(int id, String name, int points) {
        this.id = id;
        this.name = name;
        this.points = points;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getPoints() { return points; }

    @Override
    public String toString() {
        return String.format("%s (ID: %d) - %d баллов", name, id, points);
    }
}