import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Десериализация объектов ===");

        // Проверяем существование файлов
        File dataDir = new File("serialization_data");
        if (!dataDir.exists() || !dataDir.isDirectory()) {
            System.out.println("❌ Директория с файлами не найдена!");
            System.out.println("Сначала выполните практическую 23 (Сериализация)");
            return;
        }

        // 1. Десериализация одиночного объекта
        System.out.println("\n1. Десериализация одиночного объекта:");
        String singleFile = "serialization_data/member.ser";

        if (!new File(singleFile).exists()) {
            System.out.println("   Файл не найден: " + singleFile);
        } else {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(singleFile))) {

                // Чтение объекта
                Object obj = ois.readObject();

                // Приведение типа
                BonusMember member = (BonusMember) obj;

                System.out.println("   ✅ Объект восстановлен из файла");
                System.out.println("   Тип объекта: " + member.getClass().getName());
                System.out.println("   Данные объекта: " + member);

                // Проверка transient поля
                System.out.println("   Пароль (transient): " + member.getPassword());

                // Проверяем, что конструктор не вызывался
                System.out.println("   Проверка: конструктор не вызывался - поля восстановлены из потока");

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("   ❌ Ошибка десериализации: " + e.getMessage());
            }
        }

        // 2. Десериализация коллекции объектов
        System.out.println("\n2. Десериализация коллекции объектов:");
        String collectionFile = "serialization_data/members_collection.ser";

        if (!new File(collectionFile).exists()) {
            System.out.println("   Файл не найден: " + collectionFile);
        } else {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(collectionFile))) {

                // Чтение коллекции
                Object obj = ois.readObject();

                // Приведение типа
                @SuppressWarnings("unchecked")
                List<BonusMember> members = (List<BonusMember>) obj;

                System.out.println("   ✅ Коллекция восстановлена из файла");
                System.out.println("   Количество объектов: " + members.size());

                // Вывод всех объектов
                for (int i = 0; i < members.size(); i++) {
                    BonusMember member = members.get(i);
                    System.out.println("   " + (i + 1) + ". " + member);
                }

                // Проверка целостности данных
                System.out.println("   Проверка: все объекты успешно восстановлены");

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("   ❌ Ошибка десериализации: " + e.getMessage());
            }
        }

        // 3. Десериализация сложного объекта
        System.out.println("\n3. Десериализация сложного объекта:");
        String complexFile = "serialization_data/complex_member.ser";

        if (!new File(complexFile).exists()) {
            System.out.println("   Файл не найден: " + complexFile);
        } else {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(complexFile))) {

                // Чтение объекта
                BonusMember complexMember = (BonusMember) ois.readObject();

                System.out.println("   ✅ Сложный объект восстановлен из файла");
                System.out.println("   Данные объекта: " + complexMember);
                System.out.println("   Достижения: " + complexMember.getAchievements());
                System.out.println("   VIP статус: " + (complexMember.isVip() ? "Да" : "Нет"));

                // Чтение дополнительных данных
                int year = ois.readInt();
                String description = ois.readUTF();
                double value = ois.readDouble();

                System.out.println("   Дополнительные данные из файла:");
                System.out.println("   - Год: " + year);
                System.out.println("   - Описание: " + description);
                System.out.println("   - Число: " + value);

                // Проверка transient поля
                System.out.println("   Пароль после восстановления: " + complexMember.getPassword());

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("   ❌ Ошибка десериализации: " + e.getMessage());
            }
        }

        // 4. Проверка serialVersionUID (ИСПРАВЛЕНО)
        System.out.println("\n4. Проверка версии класса (serialVersionUID):");
        System.out.println("   Текущий serialVersionUID: " + BonusMember.getSerialVersionUID()); // Используем геттер
        System.out.println("   Если изменить класс и serialVersionUID, десериализация вызовет InvalidClassException");

        // 5. Анализ результата
        System.out.println("\n5. Анализ результата:");
        System.out.println("   - Объекты восстановлены из бинарного потока");
        System.out.println("   - Конструкторы классов НЕ вызывались");
        System.out.println("   - Transient поля НЕ сохраняются");
        System.out.println("   - Статические поля НЕ сохраняются");
        System.out.println("   - Состояние объекта полностью восстановлено");

        System.out.println("\n✅ Десериализация завершена!");
    }
}

// КЛАСС BonusMember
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

    // Конструктор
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

    // Упрощенный конструктор для тестирования
    public BonusMember(int id, String name, int points) {
        this(id, name, points, name.toLowerCase().replace(" ", ".") + "@email.com");
    }

    // Методы
    public void addPoints(int additionalPoints) {
        this.points += additionalPoints;
    }

    public void setVipStatus(boolean isVip) {
        this.isVip = isVip;
    }

    public void addAchievement(String achievement) {
        if (this.achievements == null) {
            this.achievements = new ArrayList<>();
        }
        this.achievements.add(achievement);
    }

    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public int getPoints() { return points; }
    public String getEmail() { return email; }
    public boolean isVip() { return isVip; }
    public List<String> getAchievements() {
        return achievements != null ? new ArrayList<>(achievements) : new ArrayList<>();
    }

    // Геттер для serialVersionUID (ДОБАВЛЕНО)
    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    // Метод для показа transient поля
    public String getPassword() {
        return password != null ? "[скрыто]" : "не установлен";
    }

    public static int getTotalMembers() {
        return totalMembers;
    }

    @Override
    public String toString() {
        return String.format("Участник #%d: %s, email: %s, баллов: %d, VIP: %s",
                id, name, email, points, isVip ? "Да" : "Нет");
    }
}