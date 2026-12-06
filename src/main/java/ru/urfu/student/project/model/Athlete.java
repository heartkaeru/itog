package ru.urfu.student.project.model;

import ru.urfu.student.project.exception.InvalidBodyCompositionException;

import java.util.Objects;

public class Athlete extends Person {
    private final double musclePercent;

    public Athlete(String name, double weight, double height, double musclePercent) {
        super(name, weight, height);
        if (!Double.isFinite(musclePercent) || musclePercent < 0 || musclePercent > 100) {
            throw new InvalidBodyCompositionException("Процент мышечной массы должен быть в диапазоне от 0 до 100");
        }
        this.musclePercent = musclePercent;
    }

    public double getMusclePercent() { return musclePercent; }

    @Override
    public String getInfo() {
        return super.getInfo() + String.format(", Мышечная масса: %.1f%% (Спортсмен)", musclePercent);
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && Double.compare(((Athlete) o).musclePercent, musclePercent) == 0;
    }

    @Override
    public int hashCode() { return Objects.hash(super.hashCode(), musclePercent); }

    @Override
    public String toString() {
        return "Athlete{" + super.toString() + ", musclePercent=" + musclePercent + "}";
    }
}
