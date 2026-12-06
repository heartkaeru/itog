package ru.urfu.student.project.app;

import ru.urfu.student.project.exception.InvalidBodyCompositionException;
import ru.urfu.student.project.exception.SnapshotCreationException;
import ru.urfu.student.project.model.Athlete;
import ru.urfu.student.project.model.HealthSnapshot;
import ru.urfu.student.project.model.Patient;
import ru.urfu.student.project.model.Person;
import ru.urfu.student.project.service.HealthMonitoringService;
import ru.urfu.student.project.service.PeopleStorageService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

public class Main {
    public static void main(String[] args) {
        PeopleStorageService storage = new PeopleStorageService(Path.of("data", "people.json"));
        List<Person> people;
        try {
            people = storage.load();
            if (people.isEmpty()) {
                people = createInitialPeople();
                storage.save(people);
                System.out.println("Создано начальное хранилище: data/people.json");
            } else {
                System.out.println("Данные восстановлены из data/people.json: " + people.size() + " человек(а)");
            }

        } catch (IOException | IllegalArgumentException | InvalidBodyCompositionException e) {
            System.out.println("Не удалось загрузить или сохранить данные: " + e.getMessage());
            return;
        }
        if (args.length > 0) {
            try {
                addPatientFromArguments(args, people, storage);
            } catch (IOException | IllegalArgumentException | InvalidBodyCompositionException e) {
                System.out.println("Не удалось добавить пациента: " + e.getMessage());
                return;
            }
        }

        System.out.println("Обработка стандартных исключений");
        try {
            new Person("Невалидный", -10, 1.75);
        } catch (IllegalArgumentException e) {
            System.out.println("Некорректные данные человека: " + e.getMessage());
        }

        for (Person person : people) System.out.println(person.getInfo());

        HealthMonitoringService service = new HealthMonitoringService();
        System.out.println("\nРекомендации");
        for (Person person : people) System.out.println(service.buildRecommendation(person));

        System.out.println("\nСнимки и сортировка по ИМТ");
        HealthSnapshot[] snapshots = new HealthSnapshot[people.size()];
        for (int i = 0; i < people.size(); i++) {
            try {
                snapshots[i] = service.createSnapshot(people.get(i));
            } catch (SnapshotCreationException e) {
                System.out.println("Ошибка создания снимка: " + e.getMessage());
            }
        }

        HealthSnapshot previousIvanSnapshot = Arrays.stream(snapshots)
                .filter(snapshot -> snapshot.subjectName().equalsIgnoreCase("Иван"))
                .findFirst().orElse(null);
        if (previousIvanSnapshot != null) {
            HealthSnapshot updatedIvanSnapshot = previousIvanSnapshot.withUpdatedWeight(98.0);
            System.out.printf("Старый замер Ивана: ИМТ %.2f (%s) | Новый замер: ИМТ %.2f (%s)%n",
                    previousIvanSnapshot.bmi(), previousIvanSnapshot.category().getRussianLabel(),
                    updatedIvanSnapshot.bmi(), updatedIvanSnapshot.category().getRussianLabel());
            for (int i = 0; i < snapshots.length; i++) {
                if (snapshots[i] == previousIvanSnapshot) {
                    snapshots[i] = updatedIvanSnapshot;
                    break;
                }
            }
        }
        for (HealthSnapshot snapshot : service.sortSnapshotsByBmi(snapshots)) {
            System.out.printf("%s -> ИМТ: %.2f (%s)%n", snapshot.subjectName(), snapshot.bmi(),
                    snapshot.category().getRussianLabel());
        }

        System.out.println("\nДемонстрация обработки ошибок");
        try {
            service.createSnapshot(null);
        } catch (SnapshotCreationException e) {
            System.out.println("Проверяемое исключение обработано: " + e.getMessage());
        }
        try {
            service.findSnapshotByName(snapshots, "Ольга");
        } catch (NoSuchElementException e) {
            System.out.println("Стандартное исключение обработано: " + e.getMessage());
        }
        try {
            new Athlete("Некорректный спортсмен", 70, 1.75, 120);
        } catch (InvalidBodyCompositionException e) {
            System.out.println("Непроверяемое исключение обработано: " + e.getMessage());
        }

        System.out.println("\ntoString(), equals() и hashCode()");
        Person p1 = new Athlete("Алексей", 85.0, 1.80, 48.5);
        Person p2 = new Athlete("Алексей", 85.0, 1.80, 48.5);
        Person p3 = new Athlete("Алексей", 85.0, 1.80, 30.0);
        System.out.println(p1);
        System.out.println("p1.equals(p2) (одинаковые данные): " + p1.equals(p2));
        System.out.println("p1.equals(p3) (разные данные): " + p1.equals(p3));
        System.out.println("Хэш-код p1: " + p1.hashCode());
        System.out.println("Хэш-код p2: " + p2.hashCode());
    }

    private static List<Person> createInitialPeople() {
        return new ArrayList<>(List.of(
                new Athlete("Алексей", 85.0, 1.80, 48.5),
                new Athlete("Дмитрий", 92.0, 1.85, 52.0),
                new Patient("Мария", 60.0, 1.68, 45),
                new Patient("Иван", 110.0, 1.75, 62)
        ));
    }

    private static void addPatientFromArguments(String[] args, List<Person> people,
                                                PeopleStorageService storage) throws IOException {
        if (args.length != 5 || !"--add-patient".equals(args[0])) {
            System.out.println("Использование: --add-patient <имя> <вес_кг> <рост_м> <возраст>");
            return;
        }

        Patient patient = new Patient(args[1], Double.parseDouble(args[2]),
                Double.parseDouble(args[3]), Integer.parseInt(args[4]));
        people.add(patient);
        storage.save(people);
        System.out.println("Добавлен и сохранён человек: " + patient.getName());
    }
}
