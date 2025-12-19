import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Сериализация объектов ===");

        // Создаём директорию для файлов
        File dataDir = new File("serialization_data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
            System.out.println("Создана директория: " + dataDir.getAbsolutePath());
        }

        // 1. Создаём объекты для сериализации
        System.out.println("\n1. Создание объектов:");

        // Одиночный объект
        BonusMember singleMember = new BonusMember(1, "Иван Иванов", 1500, "ivan@mail.com");
        System.out.println("   Одиночный объект: " + singleMember);

        // Коллекция объектов
        List<BonusMember> members = new ArrayList<>();
        members.add(new BonusMember(2, "Мария Сидорова", 2500, "maria@mail.com"));
        members.add(new BonusMember(3, "Алексей Петров", 3500, "alex@mail.com"));
        members.add(new BonusMember(4, "Ольга Ковалёва", 1800, "olga@mail.com"));

        System.out.println("   Коллекция объектов: " + members.size() + " участников");

        // 2. Сериализуем одиночный объект
        System.out.println("\n2. Сериализация одиночного объекта:");
        String singleFile = "serialization_data/member.ser";

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(singleFile))) {

            oos.writeObject(singleMember);
            System.out.println("   ✅ Объект записан в файл: " + singleFile);
            System.out.println("   Размер файла: " + new File(singleFile).length() + " байт");

        } catch (IOException e) {
            System.out.println("   ❌ Ошибка сериализации: " + e.getMessage());
        }

        // 3. Сериализуем коллекцию объектов
        System.out.println("\n3. Сериализация коллекции объектов:");
        String collectionFile = "serialization_data/members_collection.ser";

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(collectionFile))) {

            oos.writeObject(members);
            System.out.println("   ✅ Коллекция записана в файл: " + collectionFile);
            System.out.println("   Размер файла: " + new File(collectionFile).length() + " байт");

        } catch (IOException e) {
            System.out.println("   ❌ Ошибка сериализации: " + e.getMessage());
        }

        // 4. Сериализуем объект с дополнительными данными
        System.out.println("\n4. Сериализация объекта со сложной структурой:");
        String complexFile = "serialization_data/complex_member.ser";

        BonusMember complexMember = new BonusMember(5, "VIP Клиент", 5000, "vip@company.com");
        complexMember.addPoints(1000);
        complexMember.setVipStatus(true);
        complexMember.addAchievement("Лучший клиент месяца");
        complexMember.addAchievement("10000 баллов");

        System.out.println("   Сложный объект: " + complexMember);
        System.out.println("   Достижения: " + complexMember.getAchievements());

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(complexFile))) {

            oos.writeObject(complexMember);
            System.out.println("   ✅ Сложный объект записан в файл: " + complexFile);

            // Записываем дополнительную информацию
            oos.writeInt(2024); // Год
            oos.writeUTF("Данные бонусной программы"); // Описание
            oos.writeDouble(123.45); // Число с плавающей точкой

        } catch (IOException e) {
            System.out.println("   ❌ Ошибка сериализации: " + e.getMessage());
        }

        // 5. Проверяем существование файлов
        System.out.println("\n5. Проверка созданных файлов:");
        File[] files = dataDir.listFiles((dir, name) -> name.endsWith(".ser"));

        if (files != null) {
            System.out.println("   Найдено файлов: " + files.length);
            for (File file : files) {
                System.out.println("   - " + file.getName() + " (" + file.length() + " байт)");
            }
        }

        System.out.println("\n✅ Сериализация завершена!");
        System.out.println("Файлы созданы в директории: " + dataDir.getAbsolutePath());
    }
}

// Класс, поддерживающий сериализацию
class BonusMember implements Serializable {
    // serialVersionUID - версия класса для контроля совместимости
    private static final long serialVersionUID = 1L;

    // Поля разных типов
    private int id;                    // примитивный тип
    private String name;               // String (сериализуемый)
    private int points;                // примитивный тип
    private String email;              // String
    private boolean isVip;             // примитивный тип
    private transient String password; // transient - не сериализуется
    private List<String> achievements; // Collection (сериализуемая)

    // Статическое поле - не сериализуется
    private static int totalMembers = 0;

    public BonusMember(int id, String name, int points, String email) {
        this.id = id;
        this.name = name;
        this.points = points;
        this.email = email;
        this.isVip = false;
        this.password = "default123"; // Не будет сохранено при сериализации
        this.achievements = new ArrayList<>();

        totalMembers++;
    }

    // Методы
    public void addPoints(int additionalPoints) {
        this.points += additionalPoints;
    }

    public void setVipStatus(boolean isVip) {
        this.isVip = isVip;
    }

    public void addAchievement(String achievement) {
        this.achievements.add(achievement);
    }

    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public int getPoints() { return points; }
    public String getEmail() { return email; }
    public boolean isVip() { return isVip; }
    public List<String> getAchievements() { return new ArrayList<>(achievements); }

    // Метод для показа transient поля
    public String getPassword() {
        return password != null ? "[скрыто]" : "не установлен";
    }

    public static int getTotalMembers() {
        return totalMembers;
    }

    // Пользовательские методы сериализации (опционально)
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject(); // Стандартная сериализация
        // Можно добавить дополнительную логику
        System.out.println("   Запись объекта BonusMember: " + name);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject(); // Стандартная десериализация
        // Можно добавить дополнительную логику
        this.password = "restored"; // Устанавливаем значение по умолчанию
        System.out.println("   Чтение объекта BonusMember: " + name);
    }

    @Override
    public String toString() {
        return String.format("Участник #%d: %s, email: %s, баллов: %d, VIP: %s",
                id, name, email, points, isVip ? "Да" : "Нет");
    }
}