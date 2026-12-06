package ru.urfu.student.project.ui;

import ru.urfu.student.project.exception.SnapshotCreationException;
import ru.urfu.student.project.model.HealthSnapshot;
import ru.urfu.student.project.model.Patient;
import ru.urfu.student.project.model.Person;
import ru.urfu.student.project.service.HealthMonitoringService;
import ru.urfu.student.project.service.PeopleStorageService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/** Coordinates user actions in the health monitoring console application. */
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
        for (Person person : people) {
            System.out.println(healthService.buildRecommendation(person));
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
}
