package ru.urfu.student.project.ui;

import java.util.Scanner;

/** Reads and validates values entered in the console. */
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
                // Show the same validation message for malformed and out-of-range values.
            }
            System.out.println("Введите положительное число, например 65.5.");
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
                // Show the same validation message for malformed and out-of-range values.
            }
            System.out.println("Введите целое положительное число.");
        }
    }
}
