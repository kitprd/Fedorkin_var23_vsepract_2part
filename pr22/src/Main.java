public class Main {
    public static void main(String[] args) {
        System.out.println("=== Собственные исключения ===");

        // 1. Тестирование валидации участника
        System.out.println("\n1. Создание участников бонусной программы:");

        try {
            BonusMember member1 = new BonusMember(1, "Иван Иванов", 1500);
            System.out.println("   ✅ Создан: " + member1);
        } catch (InvalidMemberException e) {
            System.out.println("   ❌ Ошибка: " + e.getMessage());
        }

        try {
            BonusMember member2 = new BonusMember(2, "", 500); // Пустое имя
            System.out.println("   ✅ Создан: " + member2);
        } catch (InvalidMemberException e) {
            System.out.println("   ❌ Ошибка: " + e.getMessage());
            System.out.println("   Код ошибки: " + e.getErrorCode());
        }

        try {
            BonusMember member3 = new BonusMember(3, "Мария", -100); // Отрицательные баллы
            System.out.println("   ✅ Создан: " + member3);
        } catch (InvalidMemberException e) {
            System.out.println("   ❌ Ошибка: " + e.getMessage());
            System.out.println("   Поле с ошибкой: " + e.getFieldName());
        }

        try {
            BonusMember member4 = new BonusMember(-1, "Алексей", 1000); // Отрицательный ID
            System.out.println("   ✅ Создан: " + member4);
        } catch (InvalidMemberException e) {
            System.out.println("   ❌ Ошибка: " + e.getMessage());
            e.printDetails();
        }

        // 2. Тестирование добавления баллов
        System.out.println("\n2. Добавление баллов участникам:");

        BonusMember validMember = null;
        try {
            validMember = new BonusMember(5, "Ольга Ковалёва", 1000);
        } catch (InvalidMemberException e) {
            System.out.println("   Ошибка создания: " + e.getMessage());
        }

        if (validMember != null) {
            try {
                validMember.addPoints(500);
                System.out.println("   ✅ Добавлено 500 баллов. Новый баланс: " + validMember.getPoints());
            } catch (InvalidPointsException e) {
                System.out.println("   ❌ Ошибка добавления: " + e.getMessage());
            }

            try {
                validMember.addPoints(-200); // Отрицательное количество
                System.out.println("   ✅ Добавлено -200 баллов");
            } catch (InvalidPointsException e) {
                System.out.println("   ❌ Ошибка добавления: " + e.getMessage());
                System.out.println("   Нельзя добавлять: " + e.getInvalidValue());
            }

            try {
                validMember.addPoints(100000); // Слишком много
                System.out.println("   ✅ Добавлено 100000 баллов");
            } catch (InvalidPointsException e) {
                System.out.println("   ❌ Ошибка добавления: " + e.getMessage());
            }
        }

        // 3. Изменение уровня участника
        System.out.println("\n3. Изменение уровня участника:");

        try {
            BonusMember vipMember = new BonusMember(6, "VIP Клиент", 5000);
            vipMember.setLevel(BonusLevel.PLATINUM);
            System.out.println("   ✅ Уровень установлен: " + vipMember.getLevel());
        } catch (InvalidMemberException | LevelChangeException e) {
            System.out.println("   ❌ Ошибка: " + e.getMessage());
        }

        try {
            BonusMember basicMember = new BonusMember(7, "Новичок", 100);
            basicMember.setLevel(BonusLevel.PLATINUM); // Недостаточно баллов
            System.out.println("   ✅ Уровень установлен: " + basicMember.getLevel());
        } catch (InvalidMemberException | LevelChangeException e) {
            System.out.println("   ❌ Ошибка: " + e.getMessage());
        }

        // 4. Комплексная проверка
        System.out.println("\n4. Комплексная проверка данных:");

        try {
            validateMemberData(8, "   ", -500, BonusLevel.GOLD);
            System.out.println("   ✅ Данные валидны");
        } catch (InvalidMemberException | InvalidPointsException | LevelChangeException e) {
            System.out.println("   ❌ Ошибка валидации: " + e.getMessage());

            // Проверка типа исключения
            if (e instanceof BusinessLogicException) {
                System.out.println("   Это бизнес-логическое исключение");
            }
        }

        System.out.println("\n✅ Программа завершена!");
    }

    // Метод для комплексной проверки
    private static void validateMemberData(int id, String name, int points, BonusLevel level)
            throws InvalidMemberException, InvalidPointsException, LevelChangeException {

        // Проверяем базовые данные
        if (id <= 0) {
            throw new InvalidMemberException("ID должен быть положительным", "id", id);
        }

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidMemberException("Имя не может быть пустым", "name", 1001);
        }

        if (points < 0) {
            throw new InvalidPointsException("Количество баллов не может быть отрицательным", points);
        }

        if (points > 100000) {
            throw new InvalidPointsException("Слишком большое количество баллов", points, 100000);
        }

        // Проверяем соответствие уровня и баллов
        if (level.getMinPoints() > points) {
            throw new LevelChangeException(
                    "Недостаточно баллов для уровня " + level.getName(),
                    points,
                    level.getMinPoints()
            );
        }
    }
}

// Собственное исключение для бизнес-логики (базовый класс)
abstract class BusinessLogicException extends Exception {
    private final String errorCode;

    public BusinessLogicException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

// Собственное исключение для невалидного участника
class InvalidMemberException extends BusinessLogicException {
    private final String fieldName;
    private final Object invalidValue;

    public InvalidMemberException(String message, String fieldName, Object invalidValue) {
        super(message, "INVALID_MEMBER_" + fieldName.toUpperCase());
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;
    }

    public InvalidMemberException(String message, String errorCode) {
        this(message, "unknown", null);
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getInvalidValue() {
        return invalidValue;
    }

    public void printDetails() {
        System.out.println("   Подробности ошибки:");
        System.out.println("   - Сообщение: " + getMessage());
        System.out.println("   - Поле: " + fieldName);
        System.out.println("   - Некорректное значение: " + invalidValue);
        System.out.println("   - Код ошибки: " + getErrorCode());
    }
}

// Собственное исключение для невалидного количества баллов
class InvalidPointsException extends BusinessLogicException {
    private final int invalidValue;
    private final int maxAllowed;

    public InvalidPointsException(String message, int invalidValue) {
        this(message, invalidValue, -1);
    }

    public InvalidPointsException(String message, int invalidValue, int maxAllowed) {
        super(message, "INVALID_POINTS");
        this.invalidValue = invalidValue;
        this.maxAllowed = maxAllowed;
    }

    public int getInvalidValue() {
        return invalidValue;
    }

    public int getMaxAllowed() {
        return maxAllowed;
    }

    @Override
    public String getMessage() {
        String baseMessage = super.getMessage();
        if (maxAllowed > 0) {
            return baseMessage + " (максимум: " + maxAllowed + ", получено: " + invalidValue + ")";
        }
        return baseMessage + " (получено: " + invalidValue + ")";
    }
}

// Собственное исключение для изменения уровня
class LevelChangeException extends BusinessLogicException {
    private final int currentPoints;
    private final int requiredPoints;

    public LevelChangeException(String message, int currentPoints, int requiredPoints) {
        super(message, "LEVEL_CHANGE_ERROR");
        this.currentPoints = currentPoints;
        this.requiredPoints = requiredPoints;
    }

    public int getCurrentPoints() {
        return currentPoints;
    }

    public int getRequiredPoints() {
        return requiredPoints;
    }

    @Override
    public String getMessage() {
        return super.getMessage() + " Текущие баллы: " + currentPoints +
                ", требуется: " + requiredPoints;
    }
}

// Enum для уровней
enum BonusLevel {
    BRONZE("Бронзовый", 0),
    SILVER("Серебряный", 1000),
    GOLD("Золотой", 2000),
    PLATINUM("Платиновый", 3000);

    private final String name;
    private final int minPoints;

    BonusLevel(String name, int minPoints) {
        this.name = name;
        this.minPoints = minPoints;
    }

    public String getName() {
        return name;
    }

    public int getMinPoints() {
        return minPoints;
    }
}

// Класс участника с валидацией
class BonusMember {
    private int id;
    private String name;
    private int points;
    private BonusLevel level;

    public BonusMember(int id, String name, int points) throws InvalidMemberException {
        // Валидация в конструкторе
        if (id <= 0) {
            throw new InvalidMemberException("ID должен быть положительным числом", "id", id);
        }

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidMemberException("Имя не может быть пустым", "name", name);
        }

        if (points < 0) {
            throw new InvalidMemberException("Количество баллов не может быть отрицательным", "points", points);
        }

        this.id = id;
        this.name = name;
        this.points = points;
        this.level = BonusLevel.BRONZE; // По умолчанию
    }

    public void addPoints(int additionalPoints) throws InvalidPointsException {
        if (additionalPoints < 0) {
            throw new InvalidPointsException("Нельзя добавлять отрицательное количество баллов", additionalPoints);
        }

        if (additionalPoints > 50000) {
            throw new InvalidPointsException("Слишком большое количество баллов для добавления", additionalPoints, 50000);
        }

        this.points += additionalPoints;

        // Автоматическое повышение уровня
        updateLevel();
    }

    public void setLevel(BonusLevel newLevel) throws LevelChangeException {
        if (this.points < newLevel.getMinPoints()) {
            throw new LevelChangeException(
                    "Недостаточно баллов для уровня " + newLevel.getName(),
                    this.points,
                    newLevel.getMinPoints()
            );
        }

        this.level = newLevel;
    }

    private void updateLevel() {
        // Автоматически повышаем уровень если набрано достаточно баллов
        if (points >= BonusLevel.PLATINUM.getMinPoints()) {
            level = BonusLevel.PLATINUM;
        } else if (points >= BonusLevel.GOLD.getMinPoints()) {
            level = BonusLevel.GOLD;
        } else if (points >= BonusLevel.SILVER.getMinPoints()) {
            level = BonusLevel.SILVER;
        }
    }

    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public int getPoints() { return points; }
    public BonusLevel getLevel() { return level; }

    @Override
    public String toString() {
        return String.format("Участник #%d: %s, баллов: %d, уровень: %s",
                id, name, points, level.getName());
    }
}