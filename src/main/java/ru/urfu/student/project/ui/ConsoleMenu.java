package ru.urfu.student.project.ui;

import ru.urfu.student.project.exception.SnapshotCreationException;
import ru.urfu.student.project.exception.InvalidBodyCompositionException;
import ru.urfu.student.project.model.Athlete;
import ru.urfu.student.project.model.HealthSnapshot;
import ru.urfu.student.project.model.Patient;
import ru.urfu.student.project.model.Person;
import ru.urfu.student.project.service.HealthMonitoringService;
import ru.urfu.student.project.service.PeopleStorageService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final List<Person> people;
    private final PeopleStorageService storage;
    private final ConsoleInput input = new ConsoleInput(new Scanner(System.in));
    private final HealthMonitoringService healthService = new HealthMonitoringService();

    public ConsoleMenu(List<Person> people, PeopleStorageService storage) {
        this.people = people;
        this.storage = storage;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = input.readText("Выберите действие: ");
            if (choice == null) {
                break;
            }
            switch (choice) {
                case "1" -> showPeople();
                case "2" -> showRecommendations();
                case "3" -> addPatient();
                case "4" -> addAthlete();
                case "0" -> running = false;
                default -> System.out.println("Нет такого пункта меню.");
            }
        }
        System.out.println("Работа программы завершена.");
    }

    private void printMenu() {
        System.out.println("\nМониторинг здоровья");
        System.out.println("1. Показать людей и ИМТ");
        System.out.println("2. Получить рекомендации");
        System.out.println("3. Добавить пациента");
        System.out.println("4. Добавить спортсмена");
        System.out.println("0. Выход");
    }

    private void showPeople() {
        for (Person person : people) {
            System.out.println(person.getInfo());
        }
        try {
            HealthSnapshot[] snapshots = new HealthSnapshot[people.size()];
            for (int i = 0; i < people.size(); i++) {
                snapshots[i] = healthService.createSnapshot(people.get(i));
            }
            System.out.println("\nСортировка по ИМТ:");
            for (HealthSnapshot snapshot : healthService.sortSnapshotsByBmi(snapshots)) {
                System.out.printf("%s: %.2f (%s)%n", snapshot.subjectName(), snapshot.bmi(),
                        snapshot.category().getRussianLabel());
            }
        } catch (SnapshotCreationException e) {
            System.out.println("Не удалось рассчитать показатели: " + e.getMessage());
        }
    }

    private void showRecommendations() {
        List<Patient> patients = people.stream()
                .filter(Patient.class::isInstance)
                .map(Patient.class::cast)
                .toList();

        if (patients.isEmpty()) {
            System.out.println("В списке нет пациентов. Сначала добавьте пациента.");
            return;
        }

        System.out.println("\nВыберите пациента для рекомендации:");
        for (int i = 0; i < patients.size(); i++) {
            Patient patient = patients.get(i);
            System.out.printf("%d. %s, %d лет%n", i + 1, patient.getName(), patient.getAge());
        }

        try {
            int choice = input.readIntInRange("Номер пациента: ", 1, patients.size());
            Patient selectedPatient = patients.get(choice - 1);
            System.out.println(healthService.buildRecommendation(selectedPatient));
        } catch (IllegalStateException e) {
            System.out.println("Выбор пациента прерван: " + e.getMessage());
        }
    }

    private void addPatient() {
        try {
            String name = input.readText("Имя: ");
            if (name == null) {
                return;
            }
            double weight = input.readPositiveDouble("Вес (кг): ");
            double height = input.readPositiveDouble("Рост (м): ");
            int age = input.readPositiveInt("Возраст: ");
            Patient patient = new Patient(name, weight, height, age);
            people.add(patient);
            storage.save(people);
            System.out.println("Пациент добавлен и сохранён.");
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Не удалось добавить пациента: " + e.getMessage());
        }
    }

    private void addAthlete() {
        try {
            String name = input.readText("Имя: ");
            if (name == null) {
                return;
            }
            double weight = input.readPositiveDouble("Вес (кг): ");
            double height = input.readPositiveDouble("Рост (м): ");
            double musclePercent = input.readNonNegativeDouble("Процент мышечной массы: ");
            Athlete athlete = new Athlete(name, weight, height, musclePercent);
            people.add(athlete);
            storage.save(people);
            System.out.println("Спортсмен добавлен и сохранён.");
        } catch (InvalidBodyCompositionException e) {
            System.out.println("Не удалось добавить спортсмена: " + e.getMessage());
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Не удалось добавить спортсмена: " + e.getMessage());
        }
    }
}
