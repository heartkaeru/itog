package ru.urfu.student.project.model;

import java.util.Objects;

public abstract class Person {
    private final String name;
    private final double weight;
    private final double height;

    public Person(String name, double weight, double height) {
        this.name = Objects.requireNonNull(name, "Имя человека не должно быть null");
        if (!Double.isFinite(weight) || !Double.isFinite(height) || weight <= 0 || height <= 0) {
            throw new IllegalArgumentException("Вес и рост должны быть положительными конечными числами");
        }
        this.weight = weight;
        this.height = height;
    }

    public String getName() { return name; }
    public double getWeight() { return weight; }
    public double getHeight() { return height; }

    public double calculateBmi() {
        return weight / (height * height);
    }

    public BmiCategory getBmiCategoryEnum() {
        return BmiCategory.fromBmi(calculateBmi());
    }

    public String getBmiCategory() {
        return String.format("ИМТ: %.2f (%s)", calculateBmi(), getBmiCategoryEnum().getRussianLabel());
    }

    public String getInfo() {
        return String.format("Человек: %s, Вес: %.1f кг, Рост: %.2f м, %s",
                name, weight, height, getBmiCategory());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Double.compare(person.weight, weight) == 0
                && Double.compare(person.height, height) == 0
                && Objects.equals(name, person.name);
    }

    @Override
    public int hashCode() { return Objects.hash(name, weight, height); }

    @Override
    public String toString() {
        return "Person{name='" + name + "', weight=" + weight + ", height=" + height + "}";
    }
}
