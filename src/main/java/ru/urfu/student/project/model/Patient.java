package ru.urfu.student.project.model;

import java.util.Objects;

public class Patient extends Person {
    private final int age;

    public Patient(String name, double weight, double height, int age) {
        super(name, weight, height);
        if (age <= 0) throw new IllegalArgumentException("Возраст должен быть положительным");
        this.age = age;
    }

    public int getAge() { return age; }

    @Override
    public String getInfo() {
        return super.getInfo() + String.format(", Возраст: %d лет (Пациент)", age);
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && ((Patient) o).age == age;
    }

    @Override
    public int hashCode() { return Objects.hash(super.hashCode(), age); }

    @Override
    public String toString() {
        return "Patient{" + super.toString() + ", age=" + age + "}";
    }
}
