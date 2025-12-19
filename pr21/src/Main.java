import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Обработка исключений (try-catch) ===");
        Scanner scanner = new Scanner(System.in);

        // Пример 1: Обработка исключений при делении на ноль
        System.out.println("\n1. Деление чисел:");
        try {
            System.out.print("   Введите первое число: ");
            int a = scanner.nextInt();

            System.out.print("   Введите второе число: ");
            int b = scanner.nextInt();

            int result = divideNumbers(a, b);
            System.out.println("   Результат: " + a + " / " + b + " = " + result);
        } catch (ArithmeticException e) {
            System.out.println("   ❌ Ошибка: деление на ноль!");
        } catch (InputMismatchException e) {
            System.out.println("   ❌ Ошибка: введите целое число!");
            scanner.nextLine(); // Очищаем буфер
        }

        // Пример 2: Обработка исключений при работе с массивом
        System.out.println("\n2. Работа с массивом:");
        int[] numbers = {10, 20, 30, 40, 50};

        try {
            System.out.print("   Введите индекс элемента (0-4): ");
            int index = scanner.nextInt();

            System.out.println("   Элемент с индексом " + index + ": " + numbers[index]);

            // Дополнительная операция
            System.out.println("   Квадрат элемента: " + square(numbers[index]));
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("   ❌ Ошибка: индекс вне границ массива!");
        } catch (InputMismatchException e) {
            System.out.println("   ❌ Ошибка: введите целое число!");
            scanner.nextLine();
        }

        // Пример 3: Несколько catch блоков и finally
        System.out.println("\n3. Полная обработка с finally:");
        try {
            System.out.print("   Введите число для вычисления факториала: ");
            int n = scanner.nextInt();

            long factorial = calculateFactorial(n);
            System.out.println("   Факториал " + n + "! = " + factorial);
        } catch (IllegalArgumentException e) {
            System.out.println("   ❌ Ошибка: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("   ❌ Ошибка: введите целое число!");
            scanner.nextLine();
        } finally {
            System.out.println("   ⚡ Блок finally выполняется всегда!");
        }

        // Пример 4: Вложенные try-catch
        System.out.println("\n4. Вложенные try-catch блоки:");
        try {
            System.out.print("   Введите размер массива: ");
            int size = scanner.nextInt();

            try {
                int[] array = createArray(size);
                System.out.println("   Массив создан успешно. Длина: " + array.length);
            } catch (NegativeArraySizeException e) {
                System.out.println("   ❌ Ошибка внутри: размер массива не может быть отрицательным!");
            }
        } catch (InputMismatchException e) {
            System.out.println("   ❌ Ошибка внешняя: некорректный ввод!");
            scanner.nextLine();
        }

        // Пример 5: Перехват всех исключений
        System.out.println("\n5. Перехват всех исключений:");
        try {
            System.out.print("   Введите строку для преобразования в число: ");
            String input = scanner.next();

            int number = Integer.parseInt(input);
            System.out.println("   Число: " + number);
        } catch (NumberFormatException e) {
            System.out.println("   ❌ Ошибка преобразования: \"" + e.getMessage() + "\"");
        } catch (Exception e) {
            System.out.println("   ❌ Произошла неожиданная ошибка: " + e.getClass().getSimpleName());
        }

        scanner.close();
        System.out.println("\n✅ Программа завершена!");
    }

    // Метод, который может вызвать исключение
    private static int divideNumbers(int a, int b) {
        return a / b; // Может быть ArithmeticException
    }

    // Метод с проверкой аргумента
    private static long calculateFactorial(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Факториал отрицательного числа не определён!");
        }
        if (n > 20) {
            throw new IllegalArgumentException("Число слишком большое для long!");
        }

        long result = 1;
        for (int i = 1; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    // Метод, который может выбросить исключение
    private static int square(int x) {
        // Имитация возможной ошибки
        if (x > 10000) {
            throw new RuntimeException("Слишком большое число для обработки!");
        }
        return x * x;
    }

    // Метод создания массива
    private static int[] createArray(int size) {
        return new int[size]; // Может быть NegativeArraySizeException
    }
}