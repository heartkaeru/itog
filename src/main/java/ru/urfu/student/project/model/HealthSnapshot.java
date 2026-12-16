package ru.urfu.student.project.model;

import java.util.Objects;

public record HealthSnapshot(String subjectName, double weightKg, double heightM,
                             double bmi, BmiCategory category)
        implements Comparable<HealthSnapshot> {

    public HealthSnapshot {
        Objects.requireNonNull(subjectName, "Имя в снимке не должно быть null");
        Objects.requireNonNull(category, "Категория ИМТ не должна быть null");
        if (!Double.isFinite(weightKg) || !Double.isFinite(heightM) || weightKg <= 0 || heightM <= 0) {
            throw new IllegalArgumentException("Вес и рост в снимке должны быть положительными");
        }
        if (!Double.isFinite(bmi) || bmi <= 0) {
            throw new IllegalArgumentException("Некорректное значение ИМТ в снимке");
        }
    }

    public HealthSnapshot withUpdatedWeight(double newWeightKg) {
        if (!Double.isFinite(newWeightKg) || newWeightKg <= 0) {
            throw new IllegalArgumentException("Новый вес должен быть положительным конечным числом");
        }
        double updatedBmi = newWeightKg / (heightM * heightM);
        return new HealthSnapshot(subjectName, newWeightKg, heightM, updatedBmi, BmiCategory.fromBmi(updatedBmi));
    }

    @Override
    public int compareTo(HealthSnapshot other) {
        return Double.compare(bmi, other.bmi);
    }
}
