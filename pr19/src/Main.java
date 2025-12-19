import java.io.*;
import java.util.LinkedList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Запись данных в файл ===");

        // 1. Создаём коллекцию участников (используем LinkedList из практической 11)
        List<BonusMember> members = createMembersList();

        // 2. Создаём директорию для данных
        String directoryPath = "bonus_program_data";
        boolean dirCreated = createDirectory(directoryPath);

        if (!dirCreated) {
            System.out.println("Ошибка: не удалось создать директорию!");
            return;
        }

        // 3. Записываем данные в файл
        String filePath = directoryPath + File.separator + "members.txt";
        boolean writeSuccess = writeMembersToFile(members, filePath);

        if (writeSuccess) {
            System.out.println("\n✅ Программа выполнена успешно!");
            System.out.println("Файл создан: " + new File(filePath).getAbsolutePath());
        } else {
            System.out.println("\n❌ Ошибка при записи в файл!");
        }
    }

    // Создание коллекции участников
    private static List<BonusMember> createMembersList() {
        System.out.println("\n1. Создание коллекции участников:");

        LinkedList<BonusMember> members = new LinkedList<>();

        // Добавляем участников разными способами
        members.add(new BonusMember(1, "Иван Иванов", 1500));
        members.add(new BonusMember(2, "Мария Сидорова", 2500));
        members.addFirst(new BonusMember(3, "Алексей Петров", 3500)); // В начало
        members.addLast(new BonusMember(4, "Ольга Ковалёва", 1800));  // В конец
        members.add(new BonusMember(5, "Дмитрий Смирнов", 1200));
        members.add(new BonusMember(6, "Елена Николаева", 2800));
        members.add(new BonusMember(7, "Сергей Васильев", 950));

        System.out.println("   Создано " + members.size() + " участников");

        // Выводим список для проверки
        System.out.println("   Список участников:");
        for (int i = 0; i < members.size(); i++) {
            BonusMember member = members.get(i);
            System.out.println("   " + (i + 1) + ". " + member);
        }

        return members;
    }

    // Создание директории
    private static boolean createDirectory(String path) {
        System.out.println("\n2. Создание директории:");

        File directory = new File(path);

        // Проверяем, существует ли директория
        if (directory.exists() && directory.isDirectory()) {
            System.out.println("   Директория '" + path + "' уже существует");
            return true;
        }

        // Пытаемся создать директорию
        boolean created = directory.mkdirs();

        if (created) {
            System.out.println("   ✅ Директория '" + path + "' успешно создана");

            // Проверяем создание
            if (directory.exists() && directory.isDirectory()) {
                System.out.println("   Проверка: директория существует и доступна");
                return true;
            }
        } else {
            System.out.println("   ❌ Не удалось создать директорию '" + path + "'");
        }

        return false;
    }

    // Запись участников в файл
    private static boolean writeMembersToFile(List<BonusMember> members, String filePath) {
        System.out.println("\n3. Запись данных в файл:");
        System.out.println("   Путь к файлу: " + filePath);

        // Используем try-with-resources для автоматического закрытия потоков
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {

            // Записываем заголовок
            writer.write("=== Список участников бонусной программы ===");
            writer.newLine();
            writer.write("Всего участников: " + members.size());
            writer.newLine();
            writer.write("Дата создания: " + new java.util.Date());
            writer.newLine();
            writer.write("=".repeat(50));
            writer.newLine();
            writer.newLine();

            // Записываем данные каждого участника
            int count = 1;
            for (BonusMember member : members) {
                // Форматируем строку для записи
                String line = String.format("%d. %s (ID: %d) - %d баллов",
                        count,
                        member.getName(),
                        member.getId(),
                        member.getPoints());

                writer.write(line);
                writer.newLine();

                // Для демонстрации выводим в консоль что записываем
                System.out.println("   Записываю: " + line);

                count++;
            }

            // Записываем итоги
            writer.newLine();
            writer.write("=".repeat(50));
            writer.newLine();

            // Рассчитываем статистику
            int totalPoints = members.stream().mapToInt(BonusMember::getPoints).sum();
            double averagePoints = totalPoints / (double) members.size();

            writer.write("ИТОГО:");
            writer.newLine();
            writer.write("Всего участников: " + members.size());
            writer.newLine();
            writer.write("Общее количество баллов: " + totalPoints);
            writer.newLine();
            writer.write(String.format("Среднее количество баллов: %.2f", averagePoints));
            writer.newLine();

            System.out.println("   ✅ Данные успешно записаны в файл");
            System.out.println("   Записано " + members.size() + " записей");

            return true;

        } catch (IOException e) {
            System.out.println("   ❌ Ошибка при записи в файл: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}

// Класс участника для записи в файл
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

    // Метод для записи в файл в формате CSV
    public String toCSV() {
        return String.format("%d;%s;%d", id, name, points);
    }

    // Метод для записи в файл в JSON-like формате
    public String toJSON() {
        return String.format("{\"id\": %d, \"name\": \"%s\", \"points\": %d}",
                id, name, points);
    }
}