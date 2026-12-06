package ru.urfu.student.project.service;

import ru.urfu.student.project.exception.SnapshotCreationException;
import ru.urfu.student.project.model.BmiCategory;
import ru.urfu.student.project.model.HealthSnapshot;
import ru.urfu.student.project.model.Athlete;
import ru.urfu.student.project.model.Patient;
import ru.urfu.student.project.model.Person;

import java.util.Arrays;
import java.util.NoSuchElementException;

public class HealthMonitoringService {
    public HealthSnapshot createSnapshot(Person person) throws SnapshotCreationException {
        if (person == null) {
            throw new SnapshotCreationException("Невозможно создать снимок: данные человека не переданы");
        }
        try {
            return new HealthSnapshot(person.getName(), person.getWeight(), person.getHeight(),
                    person.calculateBmi(), person.getBmiCategoryEnum());
        } catch (IllegalArgumentException e) {
            throw new SnapshotCreationException("Не удалось создать снимок для " + person.getName()
                    + ": " + e.getMessage());
        }
    }

    public String buildRecommendation(Person person) {
        BmiCategory category = person.getBmiCategoryEnum();
        String rolePrefix = person instanceof Athlete ? "Для спортсмена"
                : person instanceof Patient ? "Для пациента" : "Общая рекомендация";
        String advice = switch (category) {
            case UNDERWEIGHT -> "увеличить калорийность рациона и добавить силовую работу для набора мышечной массы.";
            case NORMAL -> "поддерживать текущий баланс питания, сна и регулярной активности.";
            case OVERWEIGHT -> "скорректировать суточный калораж и повысить объём аэробных нагрузок.";
            case OBESE -> "обратиться к врачу для составления безопасного плана снижения веса и контроля показателей.";
        };
        return String.format("%s (%s, ИМТ %.2f): %s", rolePrefix, category.getRussianLabel(),
                person.calculateBmi(), advice);
    }

    public HealthSnapshot findSnapshotByName(HealthSnapshot[] snapshots, String name) {
        for (HealthSnapshot snapshot : snapshots) {
            if (snapshot.subjectName().equalsIgnoreCase(name)) return snapshot;
        }
        throw new NoSuchElementException("Замер для человека «" + name + "» не найден");
    }

    public HealthSnapshot[] sortSnapshotsByBmi(HealthSnapshot[] snapshots) {
        HealthSnapshot[] copy = Arrays.copyOf(snapshots, snapshots.length);
        Arrays.sort(copy);
        return copy;
    }
}
