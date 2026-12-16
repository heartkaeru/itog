package ru.urfu.student.project.app;

import ru.urfu.student.project.model.Athlete;
import ru.urfu.student.project.exception.InvalidBodyCompositionException;
import ru.urfu.student.project.model.Patient;
import ru.urfu.student.project.model.Person;
import ru.urfu.student.project.service.PeopleStorageService;
import ru.urfu.student.project.ui.ConsoleMenu;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final Path DATA_FILE = Path.of("data", "people.json");

    private Main() {}

    public static void main(String[] args) {
        PeopleStorageService storage = new PeopleStorageService(DATA_FILE);
        try {
            List<Person> people = loadPeople(storage);
            new ConsoleMenu(people, storage).run();
        } catch (IOException | IllegalArgumentException | InvalidBodyCompositionException e) {
            System.out.println("Не удалось открыть хранилище: " + e.getMessage());
        }
    }

    private static List<Person> loadPeople(PeopleStorageService storage) throws IOException {
        List<Person> people = storage.load();
        if (people.isEmpty()) {
            people = createInitialPeople();
            storage.save(people);
            System.out.println("Создано начальное хранилище: " + DATA_FILE);
        } else {
            System.out.println("Данные загружены: " + people.size() + " человек(а)");
        }
        return people;
    }

    private static List<Person> createInitialPeople() {
        return new ArrayList<>(List.of(
                new Athlete("Алексей", 85.0, 1.80, 48.5),
                new Athlete("Дмитрий", 92.0, 1.85, 52.0),
                new Patient("Мария", 60.0, 1.68, 45),
                new Patient("Иван", 110.0, 1.75, 62)
        ));
    }
}
