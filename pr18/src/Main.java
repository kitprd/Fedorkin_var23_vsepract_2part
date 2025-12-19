import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Generics: Обобщённый контейнер ===");

        // 1. Создаём участников
        BonusMember member1 = new BonusMember(1, "Иван Иванов", 1500);
        BonusMember member2 = new BonusMember(2, "Мария Сидорова", 2500);
        BonusMember member3 = new BonusMember(3, "Алексей Петров", 3500);

        // 2. Обобщённый контейнер для одного объекта
        System.out.println("\n1. Контейнер для одного объекта:");
        Container<BonusMember> singleContainer = new Container<>(member1);
        System.out.println("   Контейнер содержит: " + singleContainer.getContent());
        singleContainer.displayInfo();

        // 3. Обобщённый контейнер для коллекции объектов
        System.out.println("\n2. Контейнер для коллекции объектов:");
        List<BonusMember> membersList = new ArrayList<>();
        membersList.add(member1);
        membersList.add(member2);
        membersList.add(member3);

        CollectionContainer<BonusMember> collectionContainer =
                new CollectionContainer<>(membersList, "Участники бонусной программы");

        System.out.println("   Название коллекции: " + collectionContainer.getCollectionName());
        System.out.println("   Количество элементов: " + collectionContainer.getSize());

        // 4. Получение элемента по индексу
        System.out.println("\n3. Получение элемента по индексу:");
        BonusMember member = collectionContainer.getByIndex(1);
        System.out.println("   Элемент с индексом 1: " + member);

        // 5. Добавление нового элемента
        System.out.println("\n4. Добавление нового элемента:");
        BonusMember member4 = new BonusMember(4, "Ольга Ковалёва", 1800);
        collectionContainer.addItem(member4);
        System.out.println("   Новый размер коллекции: " + collectionContainer.getSize());

        // 6. Вывод всей коллекции
        System.out.println("\n5. Вывод всей коллекции:");
        collectionContainer.displayAll();

        // 7. Ограничение типа (только BonusMember и его наследники)
        System.out.println("\n6. Ограничение типа (extends):");

        // 7.1. Создаём наследника BonusMember
        VIPMember vipMember = new VIPMember(5, "VIP Клиент", 5000);

        // 7.2. Контейнер работает с наследниками (ковариантность)
        Container<VIPMember> vipContainer = new Container<>(vipMember);
        System.out.println("   VIP контейнер: " + vipContainer.getContent());

        // 8. Ошибка компиляции при неправильном типе
        System.out.println("\n7. Проверка типобезопасности:");
        // Container<String> stringContainer = new Container<>("Тест"); 
        // ❌ Ошибка компиляции! String не extends BonusMember

        // 9. Метод с параметром типа
        System.out.println("\n8. Метод с параметром типа:");
        BonusMember foundMember = collectionContainer.findFirst(
                m -> m.getPoints() > 2000
        );
        System.out.println("   Первый участник с >2000 баллов: " + foundMember);

        // 10. Статистика через generics
        System.out.println("\n9. Статистика коллекции:");
        BonusStats<BonusMember> stats = new BonusStats<>(membersList);
        System.out.println("   Средний балл: " + stats.getAveragePoints());
        System.out.println("   Максимальный балл: " + stats.getMaxPoints());
        System.out.println("   Минимальный балл: " + stats.getMinPoints());
    }
}

// Базовый класс участника (из предыдущих работ)
class BonusMember {
    protected int id;
    protected String name;
    protected int points;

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
        return String.format("%s (ID: %d, баллов: %d)", name, id, points);
    }
}

// Наследник для демонстрации extends
class VIPMember extends BonusMember {
    private String vipLevel;

    public VIPMember(int id, String name, int points) {
        super(id, name, points);
        this.vipLevel = "PLATINUM";
    }

    @Override
    public String toString() {
        return String.format("VIP %s (уровень: %s)", name, vipLevel);
    }
}

// 1. Обобщённый класс для одного объекта
class Container<T extends BonusMember> {
    private T content;

    // Конструктор с параметром типа
    public Container(T content) {
        this.content = content;
    }

    // Геттер
    public T getContent() {
        return content;
    }

    // Сеттер
    public void setContent(T content) {
        this.content = content;
    }

    // Метод, использующий параметр типа
    public void displayInfo() {
        System.out.println("   Содержимое контейнера: " + content);
        System.out.println("   Тип содержимого: " + content.getClass().getSimpleName());
    }

    // Метод с возвращаемым типом T
    public T getItem() {
        return content;
    }
}

// 2. Обобщённый класс для коллекции объектов
class CollectionContainer<T extends BonusMember> {
    private List<T> items;
    private String collectionName;

    public CollectionContainer(List<T> items, String collectionName) {
        this.items = new ArrayList<>(items);
        this.collectionName = collectionName;
    }

    // Метод добавления элемента
    public void addItem(T item) {
        items.add(item);
        System.out.println("   Добавлен: " + item);
    }

    // Метод получения по индексу
    public T getByIndex(int index) {
        if (index >= 0 && index < items.size()) {
            return items.get(index);
        }
        return null;
    }

    // Метод с параметром типа в сигнатуре
    public <U extends BonusMember> boolean containsItem(U item) {
        return items.contains(item);
    }

    // Поиск по условию (используем функциональный интерфейс)
    public T findFirst(java.util.function.Predicate<T> condition) {
        for (T item : items) {
            if (condition.test(item)) {
                return item;
            }
        }
        return null;
    }

    public int getSize() {
        return items.size();
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void displayAll() {
        System.out.println("   Коллекция '" + collectionName + "':");
        for (int i = 0; i < items.size(); i++) {
            System.out.println("   " + (i + 1) + ". " + items.get(i));
        }
    }
}

// 3. Обобщённый класс для статистики
class BonusStats<T extends BonusMember> {
    private List<T> members;

    public BonusStats(List<T> members) {
        this.members = new ArrayList<>(members);
    }

    // Методы статистики
    public double getAveragePoints() {
        if (members.isEmpty()) return 0;
        int sum = 0;
        for (T member : members) {
            sum += member.getPoints();
        }
        return (double) sum / members.size();
    }

    public int getMaxPoints() {
        if (members.isEmpty()) return 0;
        int max = Integer.MIN_VALUE;
        for (T member : members) {
            if (member.getPoints() > max) {
                max = member.getPoints();
            }
        }
        return max;
    }

    public int getMinPoints() {
        if (members.isEmpty()) return 0;
        int min = Integer.MAX_VALUE;
        for (T member : members) {
            if (member.getPoints() < min) {
                min = member.getPoints();
            }
        }
        return min;
    }

    // Обобщённый метод сравнения
    public <U extends BonusMember> boolean compareCollections(List<U> other) {
        return this.members.size() == other.size();
    }
}