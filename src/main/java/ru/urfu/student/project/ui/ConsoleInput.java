package ru.urfu.student.project.ui;

import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Значение не должно быть пустым.");
        }
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            String value = readText(prompt);
            if (value == null) {
                throw new IllegalStateException("Ввод завершён.");
            }
            try {
                double number = Double.parseDouble(value.replace(',', '.'));
                if (Double.isFinite(number) && number > 0) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Введите положительное число, например 65.5.");
        }
    }

    public double readNonNegativeDouble(String prompt) {
        while (true) {
            String value = readText(prompt);
            if (value == null) {
                throw new IllegalStateException("Ввод завершён.");
            }
            try {
                double number = Double.parseDouble(value.replace(',', '.'));
                if (Double.isFinite(number) && number >= 0) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Введите неотрицательное число, например 48.5.");
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            String value = readText(prompt);
            if (value == null) {
                throw new IllegalStateException("Ввод завершён.");
            }
            try {
                int number = Integer.parseInt(value);
                if (number > 0) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Введите целое положительное число.");
        }
    }

    public int readIntInRange(String prompt, int minimum, int maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("Минимум не может быть больше максимума");
        }

        while (true) {
            String value = readText(prompt);
            if (value == null) {
                throw new IllegalStateException("Ввод завершён.");
            }
            try {
                int number = Integer.parseInt(value);
                if (number >= minimum && number <= maximum) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.printf("Введите целое число от %d до %d.%n", minimum, maximum);
        }
    }

}
