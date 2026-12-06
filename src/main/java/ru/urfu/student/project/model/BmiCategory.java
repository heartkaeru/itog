package ru.urfu.student.project.model;

public enum BmiCategory {
    UNDERWEIGHT("Дефицит массы"),
    NORMAL("Норма"),
    OVERWEIGHT("Избыточный вес"),
    OBESE("Ожирение");

    private final String russianLabel;

    BmiCategory(String russianLabel) {
        this.russianLabel = russianLabel;
    }

    public String getRussianLabel() {
        return russianLabel;
    }

    public static BmiCategory fromBmi(double bmi) {
        if (!Double.isFinite(bmi) || bmi <= 0) {
            throw new IllegalArgumentException("Некорректное значение ИМТ: " + bmi);
        }
        if (bmi < 18.5) return UNDERWEIGHT;
        if (bmi <= 24.9) return NORMAL;
        if (bmi <= 29.9) return OVERWEIGHT;
        return OBESE;
    }
}
